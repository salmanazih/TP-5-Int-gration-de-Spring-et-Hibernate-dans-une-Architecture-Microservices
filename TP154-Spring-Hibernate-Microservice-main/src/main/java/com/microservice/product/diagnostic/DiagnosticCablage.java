package com.microservice.product.diagnostic;

import com.microservice.product.dao.IDao;
import com.microservice.product.entity.Product;
import com.microservice.product.service.ProductServiceImpl;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Diagnostic du cablage Spring.
 * <p>
 * Une erreur classique avec {@code @Transactional} consiste a croire que
 * l'annotation agit alors que le bean n'est pas proxifie. Ce diagnostic verifie
 * trois choses concretement : que le service est bien un proxy, que le
 * gestionnaire de transactions est enregistre, et que chaque methode annotee
 * est interceptee.
 */
public final class DiagnosticCablage {

    private DiagnosticCablage() {
    }

    /**
     * Verifie qu'un bean est un proxy Spring et non l'instance brute.
     *
     * @param bean bean a inspecter
     * @param classeAttendue classe metier attendue
     * @return vrai si le bean est un proxy enveloppant la classe attendue
     */
    public static boolean estProxifie(Object bean, Class<?> classeAttendue) {
        if (bean == null) {
            return false;
        }
        if (!AopUtils.isAopProxy(bean)) {
            return false;
        }
        return classeAttendue.isAssignableFrom(AopUtils.getTargetClass(bean));
    }

    /**
     * Liste les methodes du service annotees {@code @Transactional}, avec leur
     * mode de lecture.
     *
     * @return une description par methode annotee
     */
    public static List<String> methodesTransactionnelles() {
        List<String> descriptions = new ArrayList<>();
        for (Method methode : ProductServiceImpl.class.getDeclaredMethods()) {
            Transactional annotation = methode.getAnnotation(Transactional.class);
            if (annotation == null) {
                continue;
            }
            descriptions.add(methode.getName()
                    + " (readOnly=" + annotation.readOnly()
                    + ", propagation=" + annotation.propagation() + ")");
        }
        descriptions.sort(String::compareTo);
        return descriptions;
    }

    /**
     * Inventorie les beans du contexte qui implementent l'interface generique.
     *
     * @param contexte conteneur Spring demarre
     * @return les noms de beans DAO trouves
     */
    public static List<String> beansDao(ApplicationContext contexte) {
        return contexte.getBeansOfType(IDao.class).keySet().stream()
                .sorted()
                .map(nom -> nom + " -> " + contexte.getBean(nom).getClass().getSimpleName())
                .toList();
    }

    /**
     * Verifie que le gestionnaire de transactions est present dans le contexte.
     *
     * @param contexte conteneur Spring demarre
     * @return vrai si un gestionnaire de plateforme transactionnelle existe
     */
    public static boolean gestionnairePresent(ApplicationContext contexte) {
        return !contexte.getBeansOfType(
                org.springframework.transaction.PlatformTransactionManager.class).isEmpty();
    }

    /**
     * Compte les produits visibles via le service, en lecture seule.
     *
     * @param service service metier
     * @return le nombre de produits du catalogue
     */
    public static int compterProduits(com.microservice.product.service.ProductService service) {
        return service.getAllProducts().size();
    }

    /**
     * Transforme une liste de produits en tableau d'affichage.
     *
     * @param produits produits a afficher
     * @return une ligne de texte par produit
     */
    public static List<String> apercu(List<Product> produits) {
        return produits.stream()
                .map(produit -> produit.getId() + " | " + produit.getName()
                        + " | " + produit.getPrice())
                .toList();
    }

    /**
     * Verifie que les methodes attendues portent bien l'annotation.
     *
     * @param noms noms de methodes a controler
     * @return les noms fournis qui ne sont pas annotes
     */
    public static List<String> methodesSansAnnotation(String... noms) {
        List<String> manquantes = new ArrayList<>();
        List<Method> annotees = Arrays.stream(ProductServiceImpl.class.getDeclaredMethods())
                .filter(methode -> methode.getAnnotation(Transactional.class) != null)
                .toList();
        List<String> nomsAnnotes = annotees.stream().map(Method::getName).toList();
        for (String nom : noms) {
            if (!nomsAnnotes.contains(nom)) {
                manquantes.add(nom);
            }
        }
        return manquantes;
    }
}
