<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Chi tiết món | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<%@ include file="/WEB-INF/views/public-header.jspf" %>
<main class="shell page">
    <p><a href="<c:url value="/menu" />">← Về thực đơn</a></p>
    <article class="detail">
        <%@ include file="/WEB-INF/views/product-image.jspf" %>
        <div>
            <p class="muted"><c:out value="${product.categoryName}" /></p>
            <h1><c:out value="${product.name}" /></h1>
            <p class="price"><fmt:formatNumber value="${product.price}" pattern="#,##0" /> ₫</p>
            <span class="status"><c:out value="${product.status.label}" /></span>
            <c:if test="${not empty product.description}"><p class="description"><c:out value="${product.description}" /></p></c:if>
        </div>
    </article>
</main>
</body>
</html>
