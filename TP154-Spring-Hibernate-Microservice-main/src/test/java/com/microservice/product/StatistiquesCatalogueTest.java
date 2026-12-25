package com.microservice.product;

import com.microservice.product.diagnostic.StatistiquesCatalogue;
import com.microservice.product.entity.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifie l'apport personnel : les statistiques calculees sur le catalogue.
 */
@DisplayName("Statistiques du catalogue")
class StatistiquesCatalogueTest {

    private static Product produit(String nom, double prix) {
        Product produit = new Product(nom, prix);
        produit.setId((long) nom.hashCode());
        return produit;
    }

    @Test
    @DisplayName("la valeur totale additionne les prix")
    void valeurTotale() {
        List<Product> produits = List.of(produit("A", 10.0), produit("B", 32.5));
        assertEquals(42.5, StatistiquesCatalogue.valeurTotale(produits), 0.001);
    }

    @Test
    @DisplayName("un catalogue vide a une valeur nulle")
    void catalogueVide() {
        assertEquals(0.0, StatistiquesCatalogue.valeurTotale(List.of()), 0.001);
        assertNull(StatistiquesCatalogue.produitLePlusCher(List.of()));
    }

    @Test
    @DisplayName("le resume des prix expose nombre, moyenne et bornes")
    void resumeDesPrix() {
        List<Product> produits = List.of(
                produit("A", 10.0), produit("B", 20.0), produit("C", 60.0));
        var resume = StatistiquesCatalogue.resumeDesPrix(produits);

        assertEquals(3, resume.getCount());
        assertEquals(30.0, resume.getAverage(), 0.001);
        assertEquals(10.0, resume.getMin(), 0.001);
        assertEquals(60.0, resume.getMax(), 0.001);
    }

    @Test
    @DisplayName("le produit le plus cher est identifie")
    void produitLePlusCher() {
        List<Product> produits = List.of(
                produit("A", 10.0), produit("Chere", 999.0), produit("B", 20.0));
        assertEquals("Chere", StatistiquesCatalogue.produitLePlusCher(produits).getName());
    }

    @Test
    @DisplayName("la repartition par tranche couvre les quatre tranches")
    void repartitionParTranche() {
        List<Product> produits = List.of(
                produit("Eco", 20.0),
                produit("Standard", 120.0),
                produit("Premium", 500.0),
                produit("Luxe", 2000.0),
                produit("Luxe2", 5000.0));

        Map<StatistiquesCatalogue.TranchePrix, Long> repartition =
                StatistiquesCatalogue.repartitionParTranche(produits);

        assertEquals(4, repartition.size());
        assertEquals(1L, repartition.get(StatistiquesCatalogue.TranchePrix.ECONOMIQUE));
        assertEquals(1L, repartition.get(StatistiquesCatalogue.TranchePrix.STANDARD));
        assertEquals(1L, repartition.get(StatistiquesCatalogue.TranchePrix.PREMIUM));
        assertEquals(2L, repartition.get(StatistiquesCatalogue.TranchePrix.LUXE));
    }

    @Test
    @DisplayName("les bornes de tranche sont respectees")
    void bornesDeTranche() {
        assertEquals(StatistiquesCatalogue.TranchePrix.ECONOMIQUE,
                StatistiquesCatalogue.TranchePrix.de(49.99));
        assertEquals(StatistiquesCatalogue.TranchePrix.STANDARD,
                StatistiquesCatalogue.TranchePrix.de(50.0));
        assertEquals(StatistiquesCatalogue.TranchePrix.PREMIUM,
                StatistiquesCatalogue.TranchePrix.de(200.0));
        assertEquals(StatistiquesCatalogue.TranchePrix.LUXE,
                StatistiquesCatalogue.TranchePrix.de(1000.0));
    }

    @Test
    @DisplayName("les doublons de nom sont signales")
    void doublonsSignales() {
        List<Product> produits = List.of(
                produit("Unique", 10.0),
                produit("Repete", 20.0),
                produit("Repete", 30.0));

        assertEquals(List.of("Repete"), StatistiquesCatalogue.nomsEnDoublon(produits));
    }

    @Test
    @DisplayName("un catalogue sans doublon rend une liste vide")
    void sansDoublon() {
        List<Product> produits = List.of(produit("A", 1.0), produit("B", 2.0));
        assertTrue(StatistiquesCatalogue.nomsEnDoublon(produits).isEmpty());
    }
}
