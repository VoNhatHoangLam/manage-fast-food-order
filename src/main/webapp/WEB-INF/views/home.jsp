<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Trang chủ | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<%@ include file="/WEB-INF/views/public-header.jspf" %>
<main class="shell">
    <section class="hero" aria-labelledby="hero-title">
        <div class="hero-copy">
            <h1 id="hero-title">Giòn Lửa</h1>
            <p>Gà rán, burger và món ăn nhanh mang đi.</p>
            <a class="button" href="<c:url value="/menu" />">Xem thực đơn</a>
        </div>
        <div class="hero-photo" aria-hidden="true"></div>
    </section>
    <c:choose>
        <c:when test="${not databaseAvailable}">
            <p class="notice error home-notice" role="alert">Thực đơn đang tạm thời không khả dụng.</p>
        </c:when>
        <c:otherwise>
            <c:if test="${not empty categories}">
                <nav class="category-nav" aria-label="Danh mục món">
                    <c:forEach var="category" items="${categories}">
                        <c:url var="categoryLink" value="/menu"><c:param name="category" value="${category.id}" /></c:url>
                        <a href="<c:out value="${categoryLink}" />"><c:out value="${category.name}" /></a>
                    </c:forEach>
                </nav>
            </c:if>
            <section class="home-menu">
                <div class="section-heading">
                    <h2>Món trong thực đơn</h2>
                    <a href="<c:url value="/menu" />">Xem tất cả món →</a>
                </div>
                <%@ include file="/WEB-INF/views/product-cards.jspf" %>
            </section>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
