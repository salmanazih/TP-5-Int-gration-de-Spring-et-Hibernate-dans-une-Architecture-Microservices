package com.microservice.product.presentation;

import com.microservice.product.config.AppConfig;
import com.microservice.product.diagnostic.DiagnosticCablage;
import com.microservice.product.diagnostic.StatistiquesCatalogue;
import com.microservice.product.entity.Product;
import com.microservice.product.service.ProductService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

/**
 * Scenario de demonstration du TP.
 * <p>
 * Il suit l'ordre de l'enonce : demarrage du conteneur, verification du cablage,
 * ajout de produits via le service transactionnel, lecture, puis mise a jour et
 * suppression. Les deux dernieres etapes sont les apports personnels.
 */
public final class ApplicationProduit {

    private static final String LIGNE = "=".repeat(76);

    private ApplicationProduit() {
    }

    /**
     * @param args arguments ignores
     */
    public static void main(String[] args) {
        raccourcirLesLogs();

        try (AnnotationConfigApplicationContext contexte =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            bandeau();
            etape1Demarrage(contexte);
            etape2Cablage(contexte);

            ProductService service = contexte.getBean(ProductService.class);
            viderCatalogue(service, contexte);
            etape3Ajout(service);
            etape4Lecture(service);
            etape5MiseAJour(service);
            etape6Statistiques(service);
            etape7Suppression(service, contexte);

            cloture();
        }
    }

    private static void raccourcirLesLogs() {
        java.io.InputStream flux = ApplicationProduit.class.getClassLoader()
                .getResourceAsStream("logging.properties");
        if (flux != null) {
            try (java.io.InputStream aLire = flux) {
                java.util.logging.LogManager.getLogManager().readConfiguration(aLire);
            } catch (java.io.IOException ignore) {
                // la configuration par defaut reste acceptable
            }
        }
    }

    private static void bandeau() {
        System.out.println("+" + "-".repeat(74) + "+");
        System.out.println("| " + completer("TP 5 - MICROSERVICE PRODUCT : SPRING + HIBERNATE") + " |");
        System.out.println("| " + completer("DAO generique, transactions declaratives, couche service") + " |");
        System.out.println("| " + completer("Spring 5.3.20 - Hibernate 5.6.9 - MySQL 8 - JDK 17") + " |");
        System.out.println("| " + completer("realise par Qchiine Chaimaa") + " |");
        System.out.println("+" + "-".repeat(74) + "+");
    }

    private static String completer(String texte) {
        return texte + " ".repeat(Math.max(0, 73 - texte.length()));
    }

    private static void titre(int numero, String intitule) {
        System.out.println();
        System.out.println(LIGNE);
        System.out.println(" ETAPE " + numero + " - " + intitule);
        System.out.println(LIGNE);
    }

    private static void info(String message) {
        System.out.println("  " + message);
    }

    /**
     * Vide le catalogue pour que la demonstration soit reproductible : sans cela,
     * chaque execution empile cinq nouveaux produits et les identifiants changent.
     *
     * @param service service metier
     * @param contexte conteneur Spring, utilise pour remettre le compteur a zero
     */
    private static void viderCatalogue(ProductService service,
                                       AnnotationConfigApplicationContext contexte) {
        List<Product> existants = service.getAllProducts();
        for (Product produit : existants) {
            service.deleteProduct(produit.getId());
        }
        if (!existants.isEmpty()) {
            info("catalogue precedent vide : " + existants.size() + " produit(s) retire(s)");
        }
        reinitialiserCompteur(contexte);
    }

    /**
     * Remet le compteur d'identifiants a un pour que les captures soient
     * identiques d'une execution a l'autre.
     *
     * @param contexte conteneur Spring
     */
    private static void reinitialiserCompteur(AnnotationConfigApplicationContext contexte) {
        org.springframework.transaction.support.TransactionTemplate gabarit =
                new org.springframework.transaction.support.TransactionTemplate(
                        contexte.getBean(org.springframework.transaction.PlatformTransactionManager.class));
        org.hibernate.SessionFactory fabrique = contexte.getBean(org.hibernate.SessionFactory.class);
        gabarit.execute(statut -> {
            fabrique.getCurrentSession()
                    .createNativeQuery("alter table products auto_increment = 1")
                    .executeUpdate();
            return null;
        });
    }

    private static void etape1Demarrage(AnnotationConfigApplicationContext contexte) {
        titre(1, "Demarrage du conteneur Spring");

        SessionFactoryVerification.verifier(contexte);
        info("contexte Spring initialise avec succes");
        info("beans declares dans le conteneur : " + contexte.getBeanDefinitionCount());
    }

    private static void etape2Cablage(AnnotationConfigApplicationContext contexte) {
        titre(2, "Verification du cablage Spring et des transactions");

        ProductService service = contexte.getBean(ProductService.class);
        info("service proxifie par Spring : "
                + DiagnosticCablage.estProxifie(service,
                        com.microservice.product.service.ProductServiceImpl.class));
        info("gestionnaire de transactions present : "
                + DiagnosticCablage.gestionnairePresent(contexte));

        info("beans DAO detectes :");
        for (String description : DiagnosticCablage.beansDao(contexte)) {
            info("   " + description);
        }

        info("methodes annotees @Transactional :");
        for (String description : DiagnosticCablage.methodesTransactionnelles()) {
            info("   " + description);
        }

        List<String> oubliees = DiagnosticCablage.methodesSansAnnotation(
                "addProduct", "updateProduct", "deleteProduct", "getAllProducts");
        info("methodes d'ecriture non annotees : "
                + (oubliees.isEmpty() ? "aucune" : oubliees));
    }

    private static void etape3Ajout(ProductService service) {
        titre(3, "Ajout de produits via la couche service");

        String[][] catalogue = {
                {"Microservice Gateway", "149.99"},
                {"Passerelle de paiement", "89.50"},
                {"Broker de messages", "42.00"},
                {"Service de facturation", "1249.00"},
                {"Registre de configuration", "18.75"},
        };

        Tableau tableau = new Tableau("PRODUIT", "PRIX", "IDENTIFIANT");
        for (String[] ligne : catalogue) {
            Product produit = new Product(ligne[0], Double.parseDouble(ligne[1]));
            Long id = service.addProduct(produit);
            tableau.ligne(produit.getName(), produit.getPrice(), id);
        }
        System.out.println(tableau.rendu());

        info("un prix negatif doit etre refuse :");
        try {
            service.addProduct(new Product("Produit fautif", -10.0));
            info("   aucune exception, le controle a echoue");
        } catch (IllegalArgumentException refus) {
            info("   IllegalArgumentException : " + refus.getMessage());
        }
    }

    private static void etape4Lecture(ProductService service) {
        titre(4, "Lecture du catalogue");

        List<Product> produits = service.getAllProducts();
        Tableau tableau = new Tableau("ID", "NOM", "PRIX");
        for (Product produit : produits) {
            tableau.ligne(produit.getId(), produit.getName(), produit.getPrice());
        }
        System.out.println(tableau.rendu());

        info("total en base : " + produits.size());
        info("produits au-dessus de 100 : " + service.getProductsAbove(100.0).size());

        Long premier = produits.get(0).getId();
        info("getProduct(" + premier + ") -> " + service.getProduct(premier).orElse(null));
        info("getProduct(9999) -> " + service.getProduct(9999L));
    }

    private static void etape5MiseAJour(ProductService service) {
        titre(5, "Mise a jour et remise commerciale");

        List<Product> produits = service.getAllProducts();
        Product cible = produits.get(produits.size() - 1);
        info("avant  : " + cible);
        cible.setName(cible.getName() + " - edition 2026");
        service.updateProduct(cible);
        info("apres  : " + service.getProduct(cible.getId()).orElse(null));

        int remises = service.appliquerRemise(100.0, 10.0);
        info("remise de 10 % appliquee a " + remises + " produit(s) au-dessus de 100");
    }

    private static void etape6Statistiques(ProductService service) {
        titre(6, "Apport personnel - statistiques du catalogue");

        List<Product> produits = service.getAllProducts();
        DoubleSummaryStatistics resume = StatistiquesCatalogue.resumeDesPrix(produits);

        Tableau tableau = new Tableau("INDICATEUR", "VALEUR");
        tableau.ligne("nombre de produits", resume.getCount());
        tableau.ligne("valeur totale", String.format("%.2f", StatistiquesCatalogue.valeurTotale(produits)));
        tableau.ligne("prix moyen", String.format("%.2f", resume.getAverage()));
        tableau.ligne("prix le plus bas", String.format("%.2f", resume.getMin()));
        tableau.ligne("prix le plus haut", String.format("%.2f", resume.getMax()));
        System.out.println(tableau.rendu());

        Product cher = StatistiquesCatalogue.produitLePlusCher(produits);
        info("produit le plus cher : " + (cher == null ? "aucun" : cher.getName()));

        Tableau tranches = new Tableau("TRANCHE DE PRIX", "PRODUITS");
        Map<StatistiquesCatalogue.TranchePrix, Long> repartition =
                StatistiquesCatalogue.repartitionParTranche(produits);
        repartition.forEach((tranche, effectif) -> tranches.ligne(tranche.libelle(), effectif));
        System.out.println(tranches.rendu());

        List<String> doublons = StatistiquesCatalogue.nomsEnDoublon(produits);
        info("noms en doublon : " + (doublons.isEmpty() ? "aucun" : doublons));
    }

    private static void etape7Suppression(ProductService service,
                                          AnnotationConfigApplicationContext contexte) {
        titre(7, "Suppression et verification de l'integrite");

        List<Product> produits = service.getAllProducts();
        Product dernier = produits.get(produits.size() - 1);
        info("suppression de " + dernier.getName() + " (id " + dernier.getId() + ")");
        service.deleteProduct(dernier.getId());

        info("produits restants : " + service.getAllProducts().size());

        try {
            service.deleteProduct(9999L);
            info("aucune exception, le controle a echoue");
        } catch (IllegalArgumentException refus) {
            info("suppression d'un identifiant inconnu refusee : " + refus.getMessage());
        }

        info("beans encore vivants avant fermeture : " + contexte.getBeanDefinitionCount());
    }

    private static void cloture() {
        System.out.println();
        System.out.println(LIGNE);
        info("Scenario termine : conteneur Spring ferme, SessionFactory liberee.");
        System.out.println(LIGNE);
    }

    /** Verification minimale de la SessionFactory, isolee pour rester lisible. */
    static final class SessionFactoryVerification {

        private SessionFactoryVerification() {
        }

        static void verifier(AnnotationConfigApplicationContext contexte) {
            Object fabrique = contexte.getBean(org.hibernate.SessionFactory.class);
            boolean ouverte = !((org.hibernate.SessionFactory) fabrique).isClosed();
            info("SessionFactory initialisee : " + ouverte);
        }
    }
}
