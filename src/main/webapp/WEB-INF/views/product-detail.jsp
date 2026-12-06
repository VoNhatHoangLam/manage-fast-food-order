<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="com.fastfood.service.Cart" %>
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
        <div class="product-info">
            <p class="muted"><c:out value="${product.categoryName}" /></p>
            <h1><c:out value="${product.name}" /></h1>
            <p class="price"><fmt:formatNumber value="${product.price}" pattern="#,##0" /> ₫</p>
            <span class="status${product.status == 'AVAILABLE' ? ' status-success' : ''}"><c:out value="${product.status.label}" /></span>
            <c:if test="${not empty product.description}"><p class="description"><c:out value="${product.description}" /></p></c:if>
            <c:if test="${product.status == 'AVAILABLE'}">
                <c:choose>
                    <c:when test="${currentRole == 'CUSTOMER'}">
                        <form class="cart-form" method="post" action="<c:url value="/cart/add" />">
                            <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                            <input type="hidden" name="productId" value="${product.id}">
                            <label>Số lượng <input type="number" name="quantity" min="1" max="${Cart.MAX_QUANTITY}" value="1" required></label>
                            <label>Ghi chú (tùy chọn) <input name="note" maxlength="${Cart.MAX_NOTE_LENGTH}"></label>
                            <button type="submit">Thêm vào giỏ</button>
                        </form>
                    </c:when>
                    <c:when test="${empty currentRole}">
                        <p class="cart-form"><a class="button" href="<c:url value="/login" />">Đăng nhập để thêm vào giỏ</a></p>
                    </c:when>
                </c:choose>
            </c:if>
        </div>
    </article>
</main>
</body>
</html>
