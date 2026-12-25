package com.microservice.product.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * Configuration de la persistance.
 * <p>
 * Le {@link DataSource} est construit a partir du fichier de proprietes, puis
 * injecte dans la fabrique de sessions Hibernate qui scanne le paquet des
 * entites. Aucune connexion n'est codee en dur dans le Java.
 */
@Configuration
@PropertySource("classpath:application.properties")
public class HibernateConfig {

    private final Environment environnement;

    /**
     * @param environnement source des proprietes applicatives
     */
    @Autowired
    public HibernateConfig(Environment environnement) {
        this.environnement = environnement;
    }

    /**
     * @return la source de donnees configuree par les proprietes
     */
    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource source = new DriverManagerDataSource();
        source.setDriverClassName(environnement.getProperty("jdbc.driver"));
        source.setUrl(environnement.getProperty("jdbc.url"));
        source.setUsername(environnement.getProperty("jdbc.username"));
        source.setPassword(environnement.getProperty("jdbc.password"));
        return source;
    }

    /**
     * @return la fabrique de sessions Hibernate
     */
    @Bean
    public LocalSessionFactoryBean sessionFactory(DataSource dataSource) {
        LocalSessionFactoryBean fabrique = new LocalSessionFactoryBean();
        fabrique.setDataSource(dataSource);
        fabrique.setPackagesToScan("com.microservice.product.entity");

        Properties proprietes = new Properties();
        proprietes.put("hibernate.dialect", environnement.getProperty("hibernate.dialect"));
        proprietes.put("hibernate.show_sql", environnement.getProperty("hibernate.show_sql"));
        proprietes.put("hibernate.format_sql", environnement.getProperty("hibernate.format_sql"));
        proprietes.put("hibernate.hbm2ddl.auto",
                environnement.getProperty("hibernate.hbm2ddl.auto"));
        fabrique.setHibernateProperties(proprietes);

        return fabrique;
    }
}
