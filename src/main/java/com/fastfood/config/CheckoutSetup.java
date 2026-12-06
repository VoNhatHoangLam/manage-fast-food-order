package com.fastfood.config;

import com.fastfood.dao.CatalogDao;
import com.fastfood.dao.OrderDao;
import com.fastfood.dao.UserDao;
import com.fastfood.service.CheckoutService;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.SQLException;

@WebListener
public final class CheckoutSetup implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        var context = event.getServletContext();
        try {
            var dataSource = DatabaseConfig.fromEnvironment();
            context.setAttribute(CheckoutService.class.getName(), new CheckoutService(dataSource,
                    new CatalogDao(dataSource), new UserDao(dataSource), new OrderDao()));
        } catch (SQLException exception) {
            context.log("MariaDB configuration is unavailable. Checkout will return HTTP 503.");
        }
    }
}
