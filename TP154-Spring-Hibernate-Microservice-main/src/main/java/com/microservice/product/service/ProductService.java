package com.microservice.product.service;

import com.microservice.product.entity.Product;

import java.util.List;
import java.util.Optional;

/**
 * Contrat metier du catalogue.
 * <p>
 * Les operations de lecture et d'ecriture sont separees : les premieres sont
 * declarees en lecture seule, ce qui permet au gestionnaire de transactions
 * d'optimiser le mode de verrouillage.
 */
public interface ProductService {

    /**
     * Ajoute un produit apres validation.
     *
     * @param produit produit a enregistrer
     * @return l'identifiant genere
     */
    Long addProduct(Product produit);

    /**
     * Met a jour un produit existant.
     *
     * @param produit produit porteur des nouvelles valeurs
     */
    void updateProduct(Product produit);

    /**
     * Retire un produit du catalogue.
     *
     * @param id identifiant du produit
     */
    void deleteProduct(Long id);

    /**
     * Recherche un produit par son identifiant.
     *
     * @param id identifiant recherche
     * @return le produit, ou un Optional vide
     */
    Optional<Product> getProduct(Long id);

    /**
     * Liste tout le catalogue.
     *
     * @return les produits enregistres
     */
    List<Product> getAllProducts();

    /**
     * Liste les produits plus chers qu'un seuil.
     *
     * @param seuil prix minimal exclu
     * @return les produits correspondants
     */
    List<Product> getProductsAbove(double seuil);

    /**
     * Applique une remise a tous les produits d'une marque de prix donnee.
     *
     * @param seuil   prix minimal pour beneficier de la remise
     * @param pourcent pourcentage de remise, entre 0 et 100
     * @return le nombre de produits modifies
     */
    int appliquerRemise(double seuil, double pourcent);
}
