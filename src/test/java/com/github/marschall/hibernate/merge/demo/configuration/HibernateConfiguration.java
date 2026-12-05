package com.github.marschall.hibernate.merge.demo.configuration;

import javax.sql.DataSource;

import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.LocalEntityManagerFactoryBean;
import org.springframework.orm.jpa.hibernate.HibernateTransactionManager;
import org.springframework.orm.jpa.hibernate.SharedSessionCreator;
import org.springframework.orm.jpa.vendor.HibernateJpaDialect;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import jakarta.persistence.EntityManagerFactory;

@EnableTransactionManagement
@Configuration
public class HibernateConfiguration {

  @Bean
  public HibernateTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
    return new HibernateTransactionManager(entityManagerFactory.unwrap(SessionFactory.class));
  }

  @Bean
  public StatelessSession statelessSession(EntityManagerFactory entityManagerFactory) {
    var sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
    return SharedSessionCreator.createSharedStatelessSession(sessionFactory);
  }

  @Bean
  public LocalEntityManagerFactoryBean entityManagerFactoryBean(DataSource dataSource) {
    var factoryBean = new LocalEntityManagerFactoryBean();
    factoryBean.setDataSource(dataSource);
    factoryBean.setPackagesToScan("com.github.marschall.hibernate.merge.demo");
    factoryBean.setPersistenceUnitName("hibernate-merge-demo");
    factoryBean.setJpaDialect(new HibernateJpaDialect());
    factoryBean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
    factoryBean.getJpaPropertyMap().put(AvailableSettings.STATEMENT_BATCH_SIZE, 2);
    return factoryBean;
  }

}
