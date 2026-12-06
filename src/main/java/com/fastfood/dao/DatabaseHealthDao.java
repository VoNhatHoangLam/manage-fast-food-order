package com.fastfood.dao;

import javax.sql.DataSource;
import java.sql.SQLException;

public final class DatabaseHealthDao {
    private final DataSource dataSource;

    public DatabaseHealthDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean isReachable() throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement("SELECT 1")) {
            statement.setQueryTimeout(3);
            try (var result = statement.executeQuery()) {
                return result.next() && result.getInt(1) == 1;
            }
        }
    }
}
