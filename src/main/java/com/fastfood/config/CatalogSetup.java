package com.fastfood.config;

import com.fastfood.dao.CatalogDao;
import com.fastfood.service.CatalogService;
import com.fastfood.service.ProductImages;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.nio.file.Path;
import java.sql.SQLException;

@WebListener
public final class CatalogSetup implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent event) {
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        var context = event.getServletContext();
        String configured = System.getenv("FASTFOOD_UPLOAD_DIR");
        Path base = Path.of(System.getProperty("catalina.base")).toAbsolutePath().normalize();
        Path uploads = configured == null || configured.isBlank()
                ? base.resolve("fastfood-uploads") : Path.of(configured).toAbsolutePath().normalize();
        String webRoot = context.getRealPath("/");
        if (uploads.startsWith(base.resolve("webapps"))
                || (webRoot != null && uploads.startsWith(Path.of(webRoot).toAbsolutePath().normalize()))) {
            context.log("FASTFOOD_UPLOAD_DIR must be outside the deployed application.");
            return;
        }
        try {
            context.setAttribute(CatalogService.class.getName(),
                    new CatalogService(new CatalogDao(DatabaseConfig.fromEnvironment()), new ProductImages(uploads)));
        } catch (SQLException exception) {
            context.log("MariaDB configuration is unavailable. Catalog will return HTTP 503.");
        }
    }
}
