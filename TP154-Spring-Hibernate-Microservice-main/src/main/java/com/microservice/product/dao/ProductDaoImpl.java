package com.microservice.product.dao;

import com.microservice.product.entity.Product;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementation Hibernate du DAO produit.
 * <p>
 * Aucune transaction n'est ouverte ici : le DAO se contente d'utiliser la
 * session courante, c'est-a-dire celle que Spring a ouverte pour la methode de
 * service appelante. Le demarcage est donc entierement declaratif.
 */
@Repository
public class ProductDaoImpl implements IDao<Product> {

    private final SessionFactory sessionFactory;

    /**
     * @param sessionFactory fabrique fournie par le conteneur Spring
     */
    @Autowired
    public ProductDaoImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void save(Product entity) {
        sessionFactory.getCurrentSession().save(entity);
    }

    @Override
    public void update(Product entity) {
        sessionFactory.getCurrentSession().update(entity);
    }

    @Override
    public void delete(Product entity) {
        sessionFactory.getCurrentSession().delete(entity);
    }

    @Override
    public Product findById(Long id) {
        return sessionFactory.getCurrentSession().get(Product.class, id);
    }

    @Override
    public List<Product> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Product p order by p.id", Product.class)
                .list();
    }

    /**
     * Recherche un produit par son nom exact.
     *
     * @param nom nom recherche
     * @return le produit trouve, ou un Optional vide
     */
    public Optional<Product> findByName(String nom) {
        Query<Product> requete = sessionFactory.getCurrentSession()
                .createQuery("from Product p where lower(p.name) = lower(:nom)", Product.class);
        requete.setParameter("nom", nom);
        return requete.uniqueResultOptional();
    }

    /**
     * Liste les produits dont le prix depasse un seuil.
     *
     * @param seuil prix minimal exclu
     * @return les produits plus chers que le seuil
     */
    public List<Product> findPlusChersQue(double seuil) {
        Query<Product> requete = sessionFactory.getCurrentSession()
                .createQuery("from Product p where p.price > :seuil order by p.price desc",
                        Product.class);
        requete.setParameter("seuil", seuil);
        return requete.list();
    }
}
