package com.fastfood.config;

import com.fastfood.dao.UserDao;
import com.fastfood.service.AuthService;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.SQLException;

@WebListener
public final class AuthSetup implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent event) {
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        var context = event.getServletContext();
        try {
            var dataSource = DatabaseConfig.fromEnvironment();
            context.setAttribute(AuthService.class.getName(), new AuthService(new UserDao(dataSource), dataSource));
        } catch (SQLException exception) {
            context.log("MariaDB configuration is unavailable. Authentication will return HTTP 503.");
        }
    }
}
