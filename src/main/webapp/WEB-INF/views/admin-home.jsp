<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản trị | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body class="admin">
<%@ include file="/WEB-INF/views/admin-header.jspf" %>
<main class="shell page">
    <h1>Quản trị thực đơn</h1>
    <div class="admin-links">
        <a class="button" href="<c:url value="/admin/categories" />">Quản lý danh mục</a>
        <a class="button secondary" href="<c:url value="/admin/products" />">Quản lý món ăn</a>
    </div>
</main>
</body>
</html>
