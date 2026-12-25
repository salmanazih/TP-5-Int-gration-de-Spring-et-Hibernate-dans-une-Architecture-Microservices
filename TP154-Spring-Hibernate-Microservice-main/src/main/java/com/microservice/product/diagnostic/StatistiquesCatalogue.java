package com.microservice.product.diagnostic;

import com.microservice.product.entity.Product;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Statistiques du catalogue.
 * <p>
 * Le TP ne demande que l'ajout et la lecture d'un produit. Un responsable de
 * catalogue a pourtant besoin d'une vue chiffree : valeur totale du stock, prix
 * moyen, produit le plus cher, repartition par tranche de prix. Cette classe
 * calcule tout cela en memoire a partir de la liste fournie par le service,
 * sans ajouter la moindre requete a la couche DAO.
 */
public final class StatistiquesCatalogue {

    /** Tranches de prix utilisees pour la repartition. */
    public enum TranchePrix {

        ECONOMIQUE("moins de 50", 0, 50),
        STANDARD("50 a 200", 50, 200),
        PREMIUM("200 a 1000", 200, 1_000),
        LUXE("1000 et plus", 1_000, Double.MAX_VALUE);

        private final String libelle;
        private final double borneBasse;
        private final double borneHaute;

        TranchePrix(String libelle, double borneBasse, double borneHaute) {
            this.libelle = libelle;
            this.borneBasse = borneBasse;
            this.borneHaute = borneHaute;
        }

        public String libelle() {
            return libelle;
        }

        boolean contient(double prix) {
            return prix >= borneBasse && prix < borneHaute;
        }

        /**
         * Determine la tranche d'un prix.
         *
         * @param prix prix a classer
         * @return la tranche correspondante
         */
        public static TranchePrix de(double prix) {
            for (TranchePrix tranche : values()) {
                if (tranche.contient(prix)) {
                    return tranche;
                }
            }
            return LUXE;
        }
    }

    private StatistiquesCatalogue() {
    }

    /**
     * Calcule la valeur totale du catalogue.
     *
     * @param produits produits a additionner
     * @return la somme des prix
     */
    public static double valeurTotale(List<Product> produits) {
        return produits.stream().mapToDouble(Product::getPrice).sum();
    }

    /**
     * Produit le resume statistique des prix.
     *
     * @param produits produits a analyser
     * @return le resume (nombre, somme, min, max, moyenne)
     */
    public static DoubleSummaryStatistics resumeDesPrix(List<Product> produits) {
        return produits.stream().mapToDouble(Product::getPrice).summaryStatistics();
    }

    /**
     * Identifie le produit le plus cher.
     *
     * @param produits produits a comparer
     * @return le produit le plus cher, ou null si le catalogue est vide
     */
    public static Product produitLePlusCher(List<Product> produits) {
        return produits.stream().max(Comparator.comparingDouble(Product::getPrice)).orElse(null);
    }

    /**
     * Repartit les produits par tranche de prix.
     *
     * @param produits produits a classer
     * @return un dictionnaire tranche vers effectif, dans l'ordre des tranches
     */
    public static Map<TranchePrix, Long> repartitionParTranche(List<Product> produits) {
        Map<TranchePrix, Long> repartition = new java.util.LinkedHashMap<>();
        for (TranchePrix tranche : TranchePrix.values()) {
            repartition.put(tranche, 0L);
        }
        produits.stream()
                .collect(Collectors.groupingBy(produit -> TranchePrix.de(produit.getPrice()),
                        Collectors.counting()))
                .forEach(repartition::put);
        return repartition;
    }

    /**
     * Indique si un produit est present plusieurs fois sous le meme nom.
     *
     * @param produits produits a controler
     * @return les noms en doublon
     */
    public static List<String> nomsEnDoublon(List<Product> produits) {
        return produits.stream()
                .collect(Collectors.groupingBy(Product::getName, Collectors.counting()))
                .entrySet().stream()
                .filter(entree -> entree.getValue() > 1)
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }
}
