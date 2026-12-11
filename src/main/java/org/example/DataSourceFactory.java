package org.example;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;

/**
 * Fábrica del {@link DataSource} de MySQL usado por el servicio JDBC.
 * <p>
 * El {@link DataSource} se crea una única vez, en la primera llamada, con las credenciales
 * de las variables de entorno {@code USER} y {@code PASSWORD}.
 * </p>
 */
public class DataSourceFactory {

    private static final String url = "jdbc:mysql://localhost:3310/ad";

    private static String username = System.getenv("USER");

    private static String password = System.getenv("PASSWORD");

    private static DataSource dataSource = null;

    /**
     * Devuelve el {@link DataSource} compartido y lo crea si aún no existe.
     *
     * @return el {@link DataSource} configurado para la base de datos
     * @throws RuntimeException si no están definidas las variables de entorno {@code USER} o {@code PASSWORD}
     */
    public static DataSource getDataSource() {
        if (dataSource == null) {
            if (username == null || password == null) {
                throw new RuntimeException("Username and/or password are mandatory");
            }
            MysqlDataSource ds = new MysqlDataSource();
            ds.setURL(url);
            ds.setUser(username.trim());
            ds.setPassword(password.trim());
            dataSource = ds;
        }
        return dataSource;
    }
}
