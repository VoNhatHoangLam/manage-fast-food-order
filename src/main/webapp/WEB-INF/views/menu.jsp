<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Thực đơn | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<%@ include file="/WEB-INF/views/public-header.jspf" %>
<main class="shell page menu-page">
    <h1>Thực đơn</h1>
    <%@ include file="/WEB-INF/views/catalog-filters.jspf" %>
    <%@ include file="/WEB-INF/views/product-cards.jspf" %>
    <%@ include file="/WEB-INF/views/catalog-pagination.jspf" %>
</main>
</body>
</html>
