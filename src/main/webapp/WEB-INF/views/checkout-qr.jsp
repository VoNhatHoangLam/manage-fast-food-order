<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Thanh toán QR mô phỏng | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<%@ include file="/WEB-INF/views/public-header.jspf" %>
<main class="shell account-page">
    <div class="account-panel">
        <h1>Thanh toán QR mô phỏng</h1>
        <p class="notice warning">Mã QR chỉ dùng để minh họa. Bấm xác nhận để mô phỏng thanh toán.</p>
        <img class="payment-qr" src="<c:url value="/assets/mock-payment-qr.png" />" width="198" height="198" alt="Mã QR minh họa chứa dòng chữ GION LUA - DEMO">
        <p class="order-total"><span>Tổng tiền</span> <strong class="price"><fmt:formatNumber value="${review.total}" pattern="#,##0" /> ₫</strong></p>
        <div class="actions">
            <form method="post" action="<c:url value="/checkout/qr/confirm" />">
                <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                <input type="hidden" name="checkoutToken" value="<c:out value="${checkoutToken}" />">
                <button type="submit">Xác nhận thanh toán mô phỏng</button>
            </form>
            <a class="button secondary" href="<c:url value="/checkout" />">Quay lại kiểm tra đơn</a>
        </div>
    </div>
</main>
</body>
</html>
