package com.microservice.product.dao;

import java.util.List;

/**
 * Contrat d'acces aux donnees, generique sur le type d'entite.
 * <p>
 * Le parametre {@code <T>} evite d'ecrire une interface differente pour chaque
 * entite du microservice : les implementations heritent du meme jeu d'operations
 * et seule la classe ciblee change.
 *
 * @param <T> type d'entite persiste
 */
public interface IDao<T> {

    /**
     * Enregistre une nouvelle entite.
     *
     * @param entity entite a inserer
     */
    void save(T entity);

    /**
     * Met a jour une entite existante.
     *
     * @param entity entite porteuse des nouvelles valeurs
     */
    void update(T entity);

    /**
     * Supprime une entite.
     *
     * @param entity entite a retirer
     */
    void delete(T entity);

    /**
     * Recherche une entite par sa cle.
     *
     * @param id identifiant recherche
     * @return l'entite trouvee, ou null
     */
    T findById(Long id);

    /**
     * Liste toutes les entites du type.
     *
     * @return la liste complete
     */
    List<T> findAll();
}
