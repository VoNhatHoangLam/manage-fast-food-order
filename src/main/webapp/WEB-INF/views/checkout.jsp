<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Kiểm tra đơn hàng | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<%@ include file="/WEB-INF/views/public-header.jspf" %>
<main class="shell page">
    <h1>Kiểm tra đơn hàng</h1>
    <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
    <c:choose>
        <c:when test="${empty review.lines}">
            <p class="empty">Giỏ hàng đang trống.</p>
            <a class="button secondary" href="<c:url value="/cart" />">Về giỏ hàng</a>
        </c:when>
        <c:when test="${review.blocked}"><p class="notice error">Hãy quay lại giỏ hàng và xóa các món hiện không bán.</p></c:when>
        <c:when test="${not empty review.token}"><p class="notice warning" role="status">Giá đã thay đổi. Vui lòng kiểm tra và xác nhận giá mới.</p></c:when>
    </c:choose>
    <c:if test="${not empty review.lines}">
        <div class="order-layout">
            <div class="order-list">
                <c:forEach var="row" items="${review.lines}">
                    <article class="editor order-panel">
                        <h2><c:out value="${row.line.name}" /> × ${row.line.quantity}</h2>
                        <c:if test="${not empty row.line.note}"><p>Ghi chú: <c:out value="${row.line.note}" /></p></c:if>
                        <c:choose>
                            <c:when test="${not row.available}"><p class="status">Hiện không bán</p></c:when>
                            <c:otherwise>
                                <c:choose>
                                    <c:when test="${row.priceChanged}">
                                        <div class="price-comparison">
                                            <p>Đơn giá cũ <del><fmt:formatNumber value="${row.line.unitPrice}" pattern="#,##0" /> ₫</del></p>
                                            <p>Đơn giá mới <strong><fmt:formatNumber value="${row.currentPrice}" pattern="#,##0" /> ₫</strong></p>
                                        </div>
                                    </c:when>
                                    <c:otherwise><p>Đơn giá <fmt:formatNumber value="${row.currentPrice}" pattern="#,##0" /> ₫</p></c:otherwise>
                                </c:choose>
                                <p>Thành tiền <strong><fmt:formatNumber value="${row.subtotal}" pattern="#,##0" /> ₫</strong></p>
                            </c:otherwise>
                        </c:choose>
                    </article>
                </c:forEach>
            </div>
            <aside class="editor order-panel order-sidebar" aria-label="Thanh toán">
                <c:if test="${not review.blocked}">
                    <p class="order-total"><span>Tổng tiền</span> <strong class="price"><fmt:formatNumber value="${review.total}" pattern="#,##0" /> ₫</strong></p>
                </c:if>
                <div class="order-options">
                    <c:if test="${not empty review.token}">
                        <form method="post" action="<c:url value="/checkout/confirm-price" />">
                            <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                            <input type="hidden" name="quoteToken" value="<c:out value="${review.token}" />">
                            <button type="submit">Xác nhận giá mới</button>
                        </form>
                    </c:if>
                    <c:if test="${review.ready}">
                        <form method="post" action="<c:url value="/checkout" />">
                            <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                            <input type="hidden" name="checkoutToken" value="<c:out value="${checkoutToken}" />">
                            <button type="submit">Đặt đơn · Trả tiền khi nhận</button>
                        </form>
                        <a class="button secondary" href="<c:url value="/checkout/qr" />">Thanh toán QR mô phỏng</a>
                    </c:if>
                    <a class="order-back" href="<c:url value="/cart" />">Về giỏ hàng</a>
                </div>
            </aside>
        </div>
    </c:if>
</main>
</body>
</html>
