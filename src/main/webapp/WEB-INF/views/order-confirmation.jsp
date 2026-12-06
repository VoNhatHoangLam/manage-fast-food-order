<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Xác nhận đơn hàng | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<%@ include file="/WEB-INF/views/public-header.jspf" %>
<main class="shell account-page">
    <div class="account-panel">
        <h1>Đã đặt đơn</h1>
        <section class="pickup-code" aria-labelledby="order-code">
            <h2 id="order-code">Mã đơn <span><c:out value="${receipt.code}" /></span></h2>
            <p>Dùng mã này khi đến cửa hàng nhận món.</p>
        </section>
        <p class="order-total"><span>Tổng tiền</span> <strong class="price"><fmt:formatNumber value="${receipt.total}" pattern="#,##0" /> ₫</strong></p>
        <c:choose>
            <c:when test="${receipt.paymentStatus == 'PAID' && receipt.method == 'MOCK_QR'}">
                <p class="notice success">Đã xác nhận thanh toán QR mô phỏng.</p>
            </c:when>
            <c:when test="${receipt.paymentStatus == 'UNPAID'}"><p>Trả tiền mặt tại cửa hàng khi nhận món.</p></c:when>
        </c:choose>
        <div class="actions">
            <a class="button" href="<c:url value="/orders" />">Xem đơn hàng của tôi</a>
            <a class="button secondary" href="<c:url value="/menu" />">Về thực đơn</a>
        </div>
    </div>
</main>
</body>
</html>
