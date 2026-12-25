package com.microservice.product.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Active la gestion declarative des transactions.
 * <p>
 * Avec ce gestionnaire en place, une methode annotee {@code @Transactional}
 * ouvre une session et une transaction, les ferme en fin d'appel, et annule tout
 * en cas d'exception. Les DAO n'ont donc aucune transaction a gerer eux-memes.
 */
@Configuration
@EnableTransactionManagement
public class TransactionConfig {

    /**
     * @param sessionFactory fabrique fournie par {@link HibernateConfig}
     * @return le gestionnaire de transactions Hibernate
     */
    @Bean
    public HibernateTransactionManager transactionManager(LocalSessionFactoryBean sessionFactory) {
        HibernateTransactionManager gestionnaire = new HibernateTransactionManager();
        gestionnaire.setSessionFactory(sessionFactory.getObject());
        return gestionnaire;
    }
}
