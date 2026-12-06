package com.fastfood.controller;

import com.fastfood.model.ProductStatus;
import com.fastfood.service.CatalogService;
import com.fastfood.service.ProductImages;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.NoSuchElementException;

@WebServlet({"/menu", "/products/detail", "/products/image", "/admin/categories",
        "/admin/products", "/admin/products/image"})
@MultipartConfig(maxFileSize = ProductImages.MAX_BYTES, maxRequestSize = ProductImages.MAX_BYTES + 65536)
public final class CatalogServlet extends HttpServlet {
    private static final String CATEGORIES = "/admin/categories";
    private static final String PRODUCTS = "/admin/products";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        var catalog = catalog();
        if (catalog == null) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }
        try {
            switch (request.getServletPath()) {
                case CATEGORIES, PRODUCTS -> showAdmin(request, response, catalog);
                case "/products/image", "/admin/products/image" -> serveImage(request, response, catalog);
                case "/products/detail" -> {
                    request.setAttribute("product", catalog.product(true, id(request, "id")).orElseThrow());
                    show(request, response, "product-detail");
                }
                case "/menu" -> {
                    loadProducts(request, catalog, true);
                    show(request, response, "menu");
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (NoSuchElementException exception) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        } catch (IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException exception) {
            databaseError(response, exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String path = request.getServletPath();
        if (!CATEGORIES.equals(path) && !PRODUCTS.equals(path)) {
            response.setHeader("Allow", "GET, HEAD");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        var catalog = catalog();
        if (catalog == null) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }

        boolean categories = CATEGORIES.equals(path);
        String action = request.getParameter("action");
        try {
            boolean changed;
            if ("delete".equals(action)) {
                long id = id(request, "id");
                changed = categories ? catalog.deleteCategory(id) : catalog.softDeleteProduct(id);
            } else if ("save".equals(action)) {
                long id = optionalId(request, "id");
                changed = categories
                        ? catalog.saveCategory(id, request.getParameter("name"), request.getParameter("description"))
                        : saveProduct(request, catalog, id);
            } else {
                throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
            if (!changed) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.sendRedirect(request.getContextPath() + path + ("delete".equals(action) ? "?deleted=1" : "?saved=1"));
        } catch (IllegalArgumentException exception) {
            showAdminError(request, response, catalog, HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
        } catch (SQLException exception) {
            switch (exception.getErrorCode()) {
                case 1062 -> showAdminError(request, response, catalog, HttpServletResponse.SC_CONFLICT,
                        "Tên danh mục đã tồn tại.");
                case 1451 -> showAdminError(request, response, catalog, HttpServletResponse.SC_CONFLICT,
                        "Danh mục còn món tham chiếu nên chưa thể xóa. Hãy chuyển các món sang danh mục khác nếu phù hợp.");
                case 1452 -> showAdminError(request, response, catalog, HttpServletResponse.SC_BAD_REQUEST,
                        "Danh mục đã chọn không còn tồn tại.");
                default -> databaseError(response, exception);
            }
        }
    }

    private boolean saveProduct(HttpServletRequest request, CatalogService catalog, long id)
            throws SQLException, ServletException, IOException {
        ProductStatus status;
        try {
            String value = request.getParameter("status");
            status = value == null ? null : ProductStatus.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Chọn trạng thái món hợp lệ.");
        }
        var input = new CatalogService.ProductInput(id, id(request, "categoryId"), request.getParameter("name"),
                request.getParameter("description"), request.getParameter("price"), status,
                request.getParameter("imageUrl"), "yes".equals(request.getParameter("removeImage")));
        var part = request.getPart("image");
        if (part == null || part.getSubmittedFileName() == null || part.getSubmittedFileName().isBlank()) {
            return catalog.saveProduct(input, null);
        }
        try (var upload = part.getInputStream()) {
            return catalog.saveProduct(input, upload);
        }
    }

    private void showAdmin(HttpServletRequest request, HttpServletResponse response, CatalogService catalog)
            throws SQLException, ServletException, IOException {
        long edit = optionalId(request, "edit");
        if (CATEGORIES.equals(request.getServletPath())) {
            request.setAttribute("categories", catalog.categories(request.getParameter("q")));
            if (edit > 0) {
                request.setAttribute("editing", catalog.category(edit).orElseThrow());
            }
            show(request, response, "admin-categories");
        } else {
            loadProducts(request, catalog, false);
            request.setAttribute("statuses", ProductStatus.values());
            if (edit > 0) {
                request.setAttribute("editing", catalog.product(false, edit).orElseThrow());
            }
            show(request, response, "admin-products");
        }
    }

    private void showAdminError(HttpServletRequest request, HttpServletResponse response, CatalogService catalog,
                                int status, String message) throws ServletException, IOException {
        request.setAttribute("catalogError", message);
        response.setStatus(status);
        try {
            showAdmin(request, response, catalog);
        } catch (SQLException exception) {
            databaseError(response, exception);
        } catch (IllegalArgumentException | NoSuchElementException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void loadProducts(HttpServletRequest request, CatalogService catalog, boolean publicOnly)
            throws SQLException {
        long category = optionalId(request, "category");
        long requestedPage = optionalId(request, "page");
        int page = requestedPage == 0 ? 1 : (int) Math.min(requestedPage, 100_000);
        var products = catalog.products(publicOnly, request.getParameter("q"), category, page);
        request.setAttribute("categories", catalog.categories(""));
        request.setAttribute("selectedCategory", category);
        request.setAttribute("products", products.items());
        request.setAttribute("pageNumber", page);
        request.setAttribute("hasNext", products.hasNext());
        request.setAttribute("listPath", publicOnly ? "/menu" : PRODUCTS);
    }

    private void serveImage(HttpServletRequest request, HttpServletResponse response, CatalogService catalog)
            throws SQLException, IOException {
        var file = catalog.productImage(!request.getServletPath().startsWith("/admin/"), id(request, "id"))
                .orElseThrow();
        response.setContentType(file.getFileName().toString().endsWith(".png") ? "image/png" : "image/jpeg");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "no-store");
        response.setContentLengthLong(Files.size(file));
        Files.copy(file, response.getOutputStream());
    }

    private CatalogService catalog() {
        return (CatalogService) getServletContext().getAttribute(CatalogService.class.getName());
    }

    private static long optionalId(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null || value.isBlank() ? 0 : id(request, name);
    }

    private static long id(HttpServletRequest request, String name) {
        try {
            long value = Long.parseLong(request.getParameter(name));
            if (value > 0) {
                return value;
            }
        } catch (NumberFormatException exception) {
            // All missing or invalid identifiers share the same client error.
        }
        throw new IllegalArgumentException("Mã hoặc số trang không hợp lệ.");
    }

    private static void show(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }

    private void databaseError(HttpServletResponse response, SQLException exception) throws IOException {
        log("Catalog query failed. SQLState=" + exception.getSQLState());
        response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
    }
}
