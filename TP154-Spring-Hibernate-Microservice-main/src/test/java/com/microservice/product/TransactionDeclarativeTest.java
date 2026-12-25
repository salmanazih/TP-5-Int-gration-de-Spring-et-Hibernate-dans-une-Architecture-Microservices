package com.microservice.product;

import com.microservice.product.diagnostic.DiagnosticCablage;
import com.microservice.product.entity.Product;
import com.microservice.product.service.ProductService;
import com.microservice.product.service.ProductServiceImpl;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifie que la gestion declarative des transactions est reellement active :
 * un bean proxifie, un gestionnaire enregistre et des methodes annotees.
 */
@DisplayName("Transactions declaratives")
class TransactionDeclarativeTest {

    @AfterAll
    static void fermer() {
        SupportMicroservice.fermer();
    }

    @Test
    @DisplayName("le service est enveloppe dans un proxy transactionnel")
    void serviceProxifie() {
        ProductService service = SupportMicroservice.contexte().getBean(ProductService.class);
        assertTrue(DiagnosticCablage.estProxifie(service, ProductServiceImpl.class));
    }

    @Test
    @DisplayName("une ecriture est effectivement validee")
    void ecritureValidee() {
        SupportMicroservice.viderCatalogue();
        ProductService service = SupportMicroservice.contexte().getBean(ProductService.class);

        service.addProduct(new Product("Valide", 10.0));

        assertEquals(1L, SupportMicroservice.compter());
    }

    @Test
    @DisplayName("une ecriture refusee n'ecrit rien en base")
    void ecritureRefuseeSansTrace() {
        SupportMicroservice.viderCatalogue();
        ProductService service = SupportMicroservice.contexte().getBean(ProductService.class);

        try {
            service.addProduct(new Product("Fautif", -1.0));
        } catch (IllegalArgumentException attendu) {
            assertEquals(0L, SupportMicroservice.compter(),
                    "la validation intervient avant toute ecriture");
        }
    }

    @Test
    @DisplayName("les methodes de lecture sont declarees en lecture seule")
    void lecturesEnLectureSeule() {
        List<String> descriptions = DiagnosticCablage.methodesTransactionnelles();

        assertTrue(descriptions.stream().anyMatch(d -> d.startsWith("getAllProducts")
                && d.contains("readOnly=true")), descriptions.toString());
        assertTrue(descriptions.stream().anyMatch(d -> d.startsWith("addProduct")
                && d.contains("readOnly=false")), descriptions.toString());
    }

    @Test
    @DisplayName("aucune methode d'ecriture n'a ete oubliee")
    void aucuneOubli() {
        List<String> oubliees = DiagnosticCablage.methodesSansAnnotation(
                "addProduct", "updateProduct", "deleteProduct", "appliquerRemise");
        assertTrue(oubliees.isEmpty(), "methodes non annotees : " + oubliees);
    }

    @Test
    @DisplayName("le gestionnaire de transactions est present dans le contexte")
    void gestionnairePresent() {
        assertTrue(DiagnosticCablage.gestionnairePresent(SupportMicroservice.contexte()));
    }

    @Test
    @DisplayName("le DAO est resolu comme un unique bean generique")
    void daoUnique() {
        List<String> beans = DiagnosticCablage.beansDao(SupportMicroservice.contexte());
        assertEquals(1, beans.size());
        assertTrue(beans.get(0).contains("ProductDaoImpl"));
    }

    @Test
    @DisplayName("le DAO n'est pas proxifie : seul le service porte les transactions")
    void daoNonProxifie() {
        Object bean = SupportMicroservice.dao();
        assertFalse(org.springframework.aop.support.AopUtils.isAopProxy(bean),
                "les transactions sont portees par le service, pas par le DAO");
    }
}
