<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đơn hàng của tôi | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<%@ include file="/WEB-INF/views/public-header.jspf" %>
<main class="shell page">
    <h1>Đơn hàng của tôi</h1>
    <c:if test="${empty orders}">
        <p class="empty">Bạn chưa có đơn hàng.</p>
        <a class="button" href="<c:url value="/menu" />">Xem thực đơn</a>
    </c:if>
    <c:forEach var="order" items="${orders}">
        <c:url var="detailUrl" value="/orders/detail"><c:param name="id" value="${order.id}" /></c:url>
        <article class="editor cart-line">
            <h2><a href="<c:out value="${detailUrl}" />"><c:out value="${order.receipt.code}" /></a></h2>
            <p class="muted"><fmt:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy HH:mm" timeZone="Asia/Ho_Chi_Minh" /></p>
            <p><span class="status"><c:out value="${order.receipt.statusLabel}" /></span></p>
            <p><c:out value="${order.receipt.method.label}" /> · <c:out value="${order.receipt.paymentStatusLabel}" /></p>
            <p class="price"><fmt:formatNumber value="${order.receipt.total}" pattern="#,##0" /> ₫</p>
        </article>
    </c:forEach>
</main>
</body>
</html>
