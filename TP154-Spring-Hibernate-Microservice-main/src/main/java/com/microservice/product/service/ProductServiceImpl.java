package com.microservice.product.service;

import com.microservice.product.dao.IDao;
import com.microservice.product.dao.ProductDaoImpl;
import com.microservice.product.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Logique metier du catalogue de produits.
 * <p>
 * C'est ici, et nulle part ailleurs, que vivent les regles de gestion : un prix
 * negatif, un nom vide ou une remise hors bornes sont refuses avant d'atteindre
 * la base. Les transactions sont ouvertes par Spring autour de chaque methode
 * annotee.
 */
@Service
public class ProductServiceImpl implements ProductService {

    private static final double PRIX_MAXIMAL = 1_000_000.0;

    private final IDao<Product> productDao;
    private final ProductDaoImpl daoProduit;

    /**
     * @param productDao DAO generique injecte par le conteneur
     * @param daoProduit DAO concret, necessaire aux requetes specifiques
     */
    @Autowired
    public ProductServiceImpl(IDao<Product> productDao, ProductDaoImpl daoProduit) {
        this.productDao = productDao;
        this.daoProduit = daoProduit;
    }

    @Override
    @Transactional
    public Long addProduct(Product produit) {
        valider(produit);
        productDao.save(produit);
        return produit.getId();
    }

    @Override
    @Transactional
    public void updateProduct(Product produit) {
        if (produit == null || produit.getId() == null) {
            throw new IllegalArgumentException("Un produit a modifier doit porter un identifiant");
        }
        valider(produit);
        productDao.update(produit);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant est obligatoire");
        }
        Product produit = productDao.findById(id);
        if (produit == null) {
            throw new IllegalArgumentException("Aucun produit pour l'identifiant " + id);
        }
        productDao.delete(produit);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> getProduct(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(productDao.findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productDao.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getProductsAbove(double seuil) {
        return daoProduit.findPlusChersQue(seuil);
    }

    @Override
    @Transactional
    public int appliquerRemise(double seuil, double pourcent) {
        if (pourcent < 0 || pourcent > 100) {
            throw new IllegalArgumentException("La remise doit etre comprise entre 0 et 100 %");
        }
        List<Product> cibles = daoProduit.findPlusChersQue(seuil);
        for (Product produit : cibles) {
            produit.setPrice(arrondir(produit.getPrice() * (1 - pourcent / 100.0)));
            productDao.update(produit);
        }
        return cibles.size();
    }

    /**
     * Verifie les invariants d'un produit avant persistance.
     *
     * @param produit produit a controler
     * @throws IllegalArgumentException si une regle est enfreinte
     */
    private void valider(Product produit) {
        if (produit == null) {
            throw new IllegalArgumentException("Le produit ne peut pas etre nul");
        }
        if (produit.getName() == null || produit.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom du produit est obligatoire");
        }
        if (produit.getPrice() < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas etre negatif");
        }
        if (produit.getPrice() > PRIX_MAXIMAL) {
            throw new IllegalArgumentException("Le prix depasse le plafond autorise");
        }
    }

    private static double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }
}
