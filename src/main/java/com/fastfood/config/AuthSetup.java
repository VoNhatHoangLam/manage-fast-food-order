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
    public void contextInitialized(ServletContextEvent event) {
        var context = event.getServletContext();
        try {
            context.setAttribute(AuthService.class.getName(),
                    new AuthService(new UserDao(DatabaseConfig.fromEnvironment())));
        } catch (SQLException exception) {
            context.log("MariaDB configuration is unavailable. Authentication will return HTTP 503.");
        }
    }
}
