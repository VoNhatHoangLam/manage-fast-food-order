package com.fastfood.config;

import org.mariadb.jdbc.MariaDbDataSource;

import javax.sql.DataSource;
import java.sql.SQLException;

public final class DatabaseConfig {
    private DatabaseConfig() {
    }

    public static DataSource fromEnvironment() throws SQLException {
        String url = System.getenv("FASTFOOD_DB_URL");
        String user = System.getenv("FASTFOOD_DB_USER");
        String password = System.getenv("FASTFOOD_DB_PASSWORD");
        if (url == null || !url.startsWith("jdbc:mariadb:") || user == null || user.isBlank()) {
            throw new SQLException("Configure FASTFOOD_DB_URL and FASTFOOD_DB_USER for MariaDB.");
        }

        MariaDbDataSource dataSource = new MariaDbDataSource();
        dataSource.setUrl(url);
        dataSource.setUser(user);
        dataSource.setPassword(password == null ? "" : password);
        return dataSource;
    }
}
