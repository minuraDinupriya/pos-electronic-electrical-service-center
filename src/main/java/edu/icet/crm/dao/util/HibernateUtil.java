package edu.icet.crm.dao.util;

import edu.icet.crm.entity.CustomerEntity;
import edu.icet.crm.entity.ItemsEntity;
import edu.icet.crm.entity.OrdersEntity;
import edu.icet.crm.entity.PartEntity;
import edu.icet.crm.entity.UsersEntity;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.model.naming.ImplicitNamingStrategyJpaCompliantImpl;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

public final class HibernateUtil {
    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static synchronized void initialize() {
        if (sessionFactory == null) {
            sessionFactory = createSessionFactory();
        }
    }

    private static SessionFactory createSessionFactory() {
        StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                .configure("hibernate.cfg.xml")
                .applySettings(DatabaseConfiguration.hibernateSettings(System.getenv()))
                .build();

        try {
            Metadata metadata = new MetadataSources(standardRegistry)
                    .addAnnotatedClass(CustomerEntity.class)
                    .addAnnotatedClass(ItemsEntity.class)
                    .addAnnotatedClass(OrdersEntity.class)
                    .addAnnotatedClass(UsersEntity.class)
                    .addAnnotatedClass(PartEntity.class)
                    .getMetadataBuilder()
                    .applyImplicitNamingStrategy(ImplicitNamingStrategyJpaCompliantImpl.INSTANCE)
                    .build();

            return metadata.buildSessionFactory();
        } catch (RuntimeException e) {
            StandardServiceRegistryBuilder.destroy(standardRegistry);
            throw e;
        }
    }

    public static synchronized Session getSession() {
        initialize();
        return sessionFactory.openSession();
    }

    public static synchronized void close() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}
