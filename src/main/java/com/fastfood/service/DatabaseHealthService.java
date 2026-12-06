package com.fastfood.service;

import com.fastfood.dao.DatabaseHealthDao;

import java.sql.SQLException;

public final class DatabaseHealthService {
    private final DatabaseHealthDao databaseHealthDao;

    public DatabaseHealthService(DatabaseHealthDao databaseHealthDao) {
        this.databaseHealthDao = databaseHealthDao;
    }

    public boolean isDatabaseAvailable() throws SQLException {
        return databaseHealthDao.isReachable();
    }
}
