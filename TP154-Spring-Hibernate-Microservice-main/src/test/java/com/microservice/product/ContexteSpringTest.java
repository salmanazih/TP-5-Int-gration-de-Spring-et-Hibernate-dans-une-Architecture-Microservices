package com.microservice.product;

import com.microservice.product.config.AppConfig;
import com.microservice.product.config.HibernateConfig;
import com.microservice.product.config.TransactionConfig;
import com.microservice.product.dao.IDao;
import com.microservice.product.dao.ProductDaoImpl;
import com.microservice.product.entity.Product;
import com.microservice.product.service.ProductService;
import com.microservice.product.service.ProductServiceImpl;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.transaction.PlatformTransactionManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifie le demarrage du conteneur et le cablage des beans, comme demande a
 * l'etape 10 du TP.
 */
@DisplayName("Contexte Spring et cablage")
class ContexteSpringTest {

    @AfterAll
    static void fermer() {
        SupportMicroservice.fermer();
    }

    @Test
    @DisplayName("le conteneur demarre sur la configuration principale")
    void demarrageReussi() {
        AnnotationConfigApplicationContext contexte = SupportMicroservice.contexte();
        assertTrue(contexte.isActive());
        assertEquals(1, contexte.getBeansOfType(AppConfig.class).size(),
                "la configuration principale doit etre enregistree une seule fois");
    }

    @Test
    @DisplayName("la SessionFactory est initialisee et ouverte")
    void sessionFactoryPrete() {
        SessionFactory fabrique = SupportMicroservice.contexte().getBean(SessionFactory.class);
        assertNotNull(fabrique);
        assertFalse(fabrique.isClosed());
    }

    @Test
    @DisplayName("le gestionnaire de transactions est enregistre")
    void gestionnairePresent() {
        PlatformTransactionManager gestionnaire =
                SupportMicroservice.contexte().getBean(PlatformTransactionManager.class);
        assertNotNull(gestionnaire);
        assertEquals("HibernateTransactionManager", gestionnaire.getClass().getSimpleName());
    }

    @Test
    @DisplayName("les trois briques de configuration sont importees")
    void configurationsImportees() {
        AnnotationConfigApplicationContext contexte = SupportMicroservice.contexte();
        assertEquals(1, contexte.getBeansOfType(HibernateConfig.class).size());
        assertEquals(1, contexte.getBeansOfType(TransactionConfig.class).size());
        assertEquals(1, contexte.getBeansOfType(AppConfig.class).size());
    }

    @Test
    @DisplayName("le DAO et le service sont resolus par leur interface")
    void resolutionParInterface() {
        AnnotationConfigApplicationContext contexte = SupportMicroservice.contexte();

        assertEquals(1, contexte.getBeansOfType(IDao.class).size());
        assertEquals(1, contexte.getBeansOfType(ProductService.class).size());
        assertEquals(ProductDaoImpl.class, contexte.getBean(IDao.class).getClass());
        assertEquals(ProductServiceImpl.class,
                org.springframework.aop.support.AopUtils.getTargetClass(
                        contexte.getBean(ProductService.class)),
                "le proxy doit envelopper ProductServiceImpl");
    }

    @Test
    @DisplayName("le service est un proxy et non l'instance brute")
    void serviceProxifie() {
        ProductService service = SupportMicroservice.contexte().getBean(ProductService.class);
        assertTrue(org.springframework.aop.support.AopUtils.isAopProxy(service),
                "@Transactional doit produire un proxy");
    }

    @Test
    @DisplayName("un produit enregistre via le service est visible ensuite")
    void scenarioBoutEnBout() {
        SupportMicroservice.viderCatalogue();
        ProductService service = SupportMicroservice.contexte().getBean(ProductService.class);

        Long id = service.addProduct(new Product("Microservice Gateway", 149.99));

        assertEquals(1, service.getAllProducts().size());
        assertEquals("Microservice Gateway", service.getProduct(id).orElseThrow().getName());
    }
}
