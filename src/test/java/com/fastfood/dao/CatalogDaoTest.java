package com.fastfood.dao;

import com.fastfood.config.DatabaseConfig;
import com.fastfood.model.ProductStatus;
import com.fastfood.service.CatalogService;
import com.fastfood.service.ProductImages;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "FASTFOOD_TEST_DATABASE", matches = "true")
class CatalogDaoTest {
    @Test
    void filtersAndPaginatesPublicProductsWithoutExposingDeletedOrDiscontinuedItems(@TempDir Path uploads)
            throws Exception {
        var dataSource = DatabaseConfig.fromEnvironment();
        var catalog = new CatalogService(new CatalogDao(dataSource), new ProductImages(uploads));
        String prefix = "Catalog_" + UUID.randomUUID();
        assertTrue(catalog.saveCategory(0, prefix, "Danh mục kiểm thử"));
        long category = catalog.categories(prefix).get(0).id();
        try {
            assertTrue(catalog.saveCategory(category, prefix + " edited", "Mô tả mới"));
            assertEquals(prefix + " edited", catalog.category(category).orElseThrow().name());
            for (int item = 0; item < 13; item++) {
                ProductStatus status = item == 12 ? ProductStatus.OUT_OF_STOCK : ProductStatus.AVAILABLE;
                assertTrue(catalog.saveProduct(input(category, prefix + " " + item, status), null));
            }
            assertTrue(catalog.saveProduct(input(category, prefix + " discontinued", ProductStatus.DISCONTINUED), null));
            long hidden = catalog.products(false, prefix + " discontinued", category, 1).items().get(0).id();
            assertTrue(catalog.product(false, hidden).isPresent());
            assertTrue(catalog.product(true, hidden).isEmpty());

            var first = catalog.products(true, prefix, category, 1);
            assertEquals(12, first.items().size());
            assertTrue(first.hasNext());
            assertEquals(1, catalog.products(true, prefix, category, 2).items().size());
            assertTrue(catalog.products(true, prefix + "%", category, 1).items().isEmpty());
            var unavailable = first.items().get(0);
            long available = first.items().get(1).id();
            assertEquals(Set.of(available), catalog.availableProducts(List.of(available, unavailable.id(), hidden)).keySet());
            assertEquals(ProductStatus.OUT_OF_STOCK, catalog.product(true, unavailable.id()).orElseThrow().status());
            assertTrue(catalog.softDeleteProduct(unavailable.id()));
            assertFalse(catalog.softDeleteProduct(unavailable.id()));
            assertTrue(catalog.product(true, unavailable.id()).isEmpty());
            assertTrue(catalog.product(false, unavailable.id()).isEmpty());
            assertTrue(catalog.availableProducts(List.of(unavailable.id())).isEmpty());
            assertEquals(1451, assertThrows(SQLException.class, () -> catalog.deleteCategory(category)).getErrorCode());
        } finally {
            try (var connection = dataSource.getConnection();
                 var delete = connection.prepareStatement("DELETE FROM products WHERE category_id = ?")) {
                delete.setLong(1, category);
                delete.executeUpdate();
            }
            catalog.deleteCategory(category);
        }
    }

    private static CatalogService.ProductInput input(long category, String name, ProductStatus status) {
        return new CatalogService.ProductInput(0, category, name, "Mô tả", "35000", status, null, false);
    }
}
