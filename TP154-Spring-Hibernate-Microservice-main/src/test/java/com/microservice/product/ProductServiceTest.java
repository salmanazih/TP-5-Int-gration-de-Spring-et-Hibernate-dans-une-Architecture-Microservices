package com.microservice.product;

import com.microservice.product.entity.Product;
import com.microservice.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifie les operations metier du catalogue, telles que decrites a l'etape 8
 * du TP : validation du prix, ajout, lecture et suppression.
 */
@DisplayName("Service du catalogue de produits")
class ProductServiceTest {

    private ProductService service;

    @BeforeEach
    void preparer() {
        service = SupportMicroservice.contexte().getBean(ProductService.class);
        SupportMicroservice.viderCatalogue();
    }

    @Test
    @DisplayName("un produit valide est enregistre et recoit un identifiant")
    void ajoutValide() {
        Product produit = new Product("Microservice Gateway", 149.99);

        Long id = service.addProduct(produit);

        assertNotNull(id);
        assertTrue(id > 0, "GenerationType.IDENTITY doit remplir la cle");
        assertEquals(1L, SupportMicroservice.compter());
    }

    @Test
    @DisplayName("un prix negatif est refuse par la couche service")
    void prixNegatifRefuse() {
        Product fautif = new Product("Produit fautif", -10.0);

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> service.addProduct(fautif));
        assertEquals("Le prix ne peut pas etre negatif", erreur.getMessage());
        assertEquals(0L, SupportMicroservice.compter(),
                "aucune ligne ne doit avoir ete ecrite");
    }

    @Test
    @DisplayName("un nom vide est refuse")
    void nomObligatoire() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct(new Product("  ", 10.0)));
    }

    @Test
    @DisplayName("un prix au-dela du plafond est refuse")
    void prixPlafond() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct(new Product("Trop cher", 2_000_000.0)));
    }

    @Test
    @DisplayName("le catalogue est relu dans l'ordre des identifiants")
    void lectureComplete() {
        service.addProduct(new Product("A", 10.0));
        service.addProduct(new Product("B", 20.0));
        service.addProduct(new Product("C", 30.0));

        List<Product> produits = service.getAllProducts();
        assertEquals(3, produits.size());
        assertEquals(List.of("A", "B", "C"),
                produits.stream().map(Product::getName).toList());
    }

    @Test
    @DisplayName("la recherche par identifiant restitue le produit")
    void rechercheParIdentifiant() {
        Long id = service.addProduct(new Product("Broker", 42.0));

        Optional<Product> trouve = service.getProduct(id);
        assertTrue(trouve.isPresent());
        assertEquals("Broker", trouve.get().getName());
        assertEquals(42.0, trouve.get().getPrice(), 0.001);
    }

    @Test
    @DisplayName("une recherche sur un identifiant inconnu rend un Optional vide")
    void identifiantInconnu() {
        assertTrue(service.getProduct(9999L).isEmpty());
        assertTrue(service.getProduct(null).isEmpty());
    }

    @Test
    @DisplayName("la mise a jour change le nom persiste")
    void miseAJour() {
        Long id = service.addProduct(new Product("Ancien nom", 15.0));
        Product produit = service.getProduct(id).orElseThrow();
        produit.setName("Nouveau nom");
        produit.setPrice(19.5);

        service.updateProduct(produit);

        Product relu = service.getProduct(id).orElseThrow();
        assertEquals("Nouveau nom", relu.getName());
        assertEquals(19.5, relu.getPrice(), 0.001);
    }

    @Test
    @DisplayName("la mise a jour refuse un produit sans identifiant")
    void miseAJourSansIdentifiant() {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateProduct(new Product("Fantome", 5.0)));
    }

    @Test
    @DisplayName("la suppression retire le produit du catalogue")
    void suppression() {
        Long id = service.addProduct(new Product("Temporaire", 5.0));

        service.deleteProduct(id);

        assertTrue(service.getProduct(id).isEmpty());
        assertEquals(0L, SupportMicroservice.compter());
    }

    @Test
    @DisplayName("supprimer un identifiant inconnu est refuse")
    void suppressionInconnue() {
        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> service.deleteProduct(9999L));
        assertTrue(erreur.getMessage().contains("9999"));
    }

    @Test
    @DisplayName("les produits au-dessus d'un seuil sont filtres")
    void filtreParPrix() {
        service.addProduct(new Product("Petit", 10.0));
        service.addProduct(new Product("Moyen", 150.0));
        service.addProduct(new Product("Gros", 1500.0));

        List<Product> chers = service.getProductsAbove(100.0);
        assertEquals(2, chers.size());
        assertEquals(List.of("Gros", "Moyen"),
                chers.stream().map(Product::getName).toList());
    }

    @Test
    @DisplayName("une remise s'applique aux produits au-dessus du seuil")
    void remise() {
        service.addProduct(new Product("Petit", 10.0));
        Long cible = service.addProduct(new Product("Moyen", 200.0));

        int modifies = service.appliquerRemise(100.0, 10.0);

        assertEquals(1, modifies);
        assertEquals(180.0, service.getProduct(cible).orElseThrow().getPrice(), 0.001);
    }

    @Test
    @DisplayName("une remise hors bornes est refusee")
    void remiseHorsBornes() {
        assertThrows(IllegalArgumentException.class, () -> service.appliquerRemise(100.0, 150.0));
        assertThrows(IllegalArgumentException.class, () -> service.appliquerRemise(100.0, -5.0));
    }
}
