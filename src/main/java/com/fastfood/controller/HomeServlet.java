package com.fastfood.controller;

import com.fastfood.config.DatabaseConfig;
import com.fastfood.dao.DatabaseHealthDao;
import com.fastfood.service.DatabaseHealthService;
import com.fastfood.service.CatalogService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("")
public final class HomeServlet extends HttpServlet {
    private DatabaseHealthService healthService;

    @Override
    public void init() {
        try {
            healthService = new DatabaseHealthService(
                    new DatabaseHealthDao(DatabaseConfig.fromEnvironment()));
        } catch (SQLException exception) {
            log("MariaDB configuration is missing or invalid.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean databaseAvailable = false;
        try {
            databaseAvailable = healthService != null && healthService.isDatabaseAvailable();
            var catalog = (CatalogService) getServletContext().getAttribute(CatalogService.class.getName());
            if (databaseAvailable && catalog != null) {
                request.setAttribute("categories", catalog.categories(""));
                request.setAttribute("products", catalog.featuredProducts());
            }
        } catch (SQLException exception) {
            databaseAvailable = false;
            log("MariaDB connectivity check failed. SQLState=" + exception.getSQLState());
        }

        response.setHeader("Cache-Control", "no-store");
        if (!databaseAvailable) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
        request.setAttribute("databaseAvailable", databaseAvailable);
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
