package com.microservice.product;

import com.microservice.product.config.AppConfig;
import com.microservice.product.dao.ProductDaoImpl;
import com.microservice.product.entity.Product;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/**
 * Outils partages par les tests du microservice.
 * <p>
 * Le conteneur Spring n'est demarre qu'une seule fois, puis reutilise : c'est
 * lui qui porte la SessionFactory et le gestionnaire de transactions. Le
 * catalogue est vide avant chaque test pour que les compteurs restent
 * previsibles.
 */
final class SupportMicroservice {

    private static AnnotationConfigApplicationContext contexte;
    private static ProductDaoImpl dao;
    private static TransactionTemplate gabarit;

    private SupportMicroservice() {
    }

    /**
     * Demarre le conteneur au premier appel.
     *
     * @return le conteneur Spring pret a l'emploi
     */
    static synchronized AnnotationConfigApplicationContext contexte() {
        if (contexte == null) {
            contexte = new AnnotationConfigApplicationContext(AppConfig.class);
            dao = contexte.getBean(ProductDaoImpl.class);
            gabarit = new TransactionTemplate(
                    contexte.getBean(PlatformTransactionManager.class));
        }
        return contexte;
    }

    /**
     * @return le DAO produit
     */
    static ProductDaoImpl dao() {
        contexte();
        return dao;
    }

    /**
     * @return un gabarit transactionnel pour les operations de preparation
     */
    static TransactionTemplate gabarit() {
        contexte();
        return gabarit;
    }

    /**
     * Vide le catalogue dans une transaction.
     */
    static void viderCatalogue() {
        contexte();
        gabarit.execute(statut -> {
            List<Product> produits = dao.findAll();
            for (Product produit : produits) {
                dao.delete(produit);
            }
            return null;
        });
    }

    /**
     * Insere des produits dans une seule transaction.
     *
     * @param produits produits a enregistrer
     */
    static void inserer(Product... produits) {
        contexte();
        gabarit.execute(statut -> {
            for (Product produit : produits) {
                dao.save(produit);
            }
            return null;
        });
    }

    /**
     * Compte les produits presents.
     *
     * @return le nombre de lignes de la table products
     */
    static long compter() {
        contexte();
        return gabarit.execute(statut -> (long) dao.findAll().size());
    }

    /**
     * Ferme le conteneur en fin de suite.
     */
    static synchronized void fermer() {
        if (contexte != null && contexte.isActive()) {
            contexte.close();
        }
        contexte = null;
        dao = null;
        gabarit = null;
    }
}
