<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<c:set var="receipt" value="${order.summary.receipt}" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Chi tiết đơn hàng | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<%@ include file="/WEB-INF/views/public-header.jspf" %>
<main class="shell page customer-order">
    <p><a href="<c:url value="/orders" />">← Về đơn hàng của tôi</a></p>
    <h1>Đơn <c:out value="${receipt.code}" /></h1>
    <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
    <%@ include file="/WEB-INF/views/order-summary.jspf" %>
    <c:if test="${receipt.status == 'ORDERED'}">
        <form class="editor order-panel cart-form" method="post" action="<c:url value="/orders/cancel" />">
            <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
            <input type="hidden" name="id" value="${order.summary.id}">
            <label>Lý do hủy (tùy chọn) <textarea name="reason" maxlength="${maxCancelReason}" rows="2"></textarea></label>
            <button class="delete" type="submit">Hủy đơn</button>
        </form>
    </c:if>
</main>
</body>
</html>
