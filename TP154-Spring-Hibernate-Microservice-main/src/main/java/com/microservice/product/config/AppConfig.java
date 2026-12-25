package com.microservice.product.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Configuration principale du microservice.
 * <p>
 * Elle assemble les trois briques : la persistance, la gestion transactionnelle
 * et le balayage des composants. C'est le seul point d'entree necessaire pour
 * demarrer le conteneur Spring.
 */
@Configuration
@ComponentScan(basePackages = "com.microservice.product")
@Import({HibernateConfig.class, TransactionConfig.class})
public class AppConfig {
}
