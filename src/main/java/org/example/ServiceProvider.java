package org.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;


/**
 * Punto único de acceso a la {@link SessionFactory} de Hibernate, creada a partir de
 * {@code hibernate.cfg.xml}.
 */
public class ServiceProvider {

    private final static SessionFactory SESSION_FACTORY = new Configuration()
            .configure()
            .buildSessionFactory();

    private ServiceProvider() {}

    /**
     * Devuelve la {@link SessionFactory} de la aplicación.
     *
     * @return la {@link SessionFactory} compartida
     */
    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

}
