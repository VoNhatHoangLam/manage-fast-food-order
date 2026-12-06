package com.fastfood.config;

import com.fastfood.dao.CatalogDao;
import com.fastfood.dao.OrderDao;
import com.fastfood.dao.UserDao;
import com.fastfood.service.CheckoutService;
import com.fastfood.service.OrderService;
import com.fastfood.service.ReportService;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.SQLException;

@WebListener
public final class CheckoutSetup implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent event) {
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        var context = event.getServletContext();
        try {
            var dataSource = DatabaseConfig.fromEnvironment();
            var users = new UserDao(dataSource);
            var orders = new OrderDao();
            context.setAttribute(CheckoutService.class.getName(), new CheckoutService(dataSource,
                    new CatalogDao(dataSource), users, orders));
            context.setAttribute(OrderService.class.getName(), new OrderService(dataSource, users, orders));
            context.setAttribute(ReportService.class.getName(), new ReportService(dataSource));
        } catch (SQLException exception) {
            context.log("MariaDB configuration is unavailable. Checkout, orders and reports will return HTTP 503.");
        }
    }
}
