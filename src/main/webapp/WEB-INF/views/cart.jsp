<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Giỏ hàng | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<%@ include file="/WEB-INF/views/public-header.jspf" %>
<main class="shell page">
    <h1>Giỏ hàng</h1>
    <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
    <c:choose>
        <c:when test="${empty lines}">
            <p class="empty">Giỏ hàng đang trống.</p>
            <a class="button" href="<c:url value="/menu" />">Xem thực đơn</a>
        </c:when>
        <c:otherwise>
            <div class="order-layout">
                <div class="order-list">
                    <c:forEach var="line" items="${lines}">
                        <article class="editor order-panel">
                            <h2><c:out value="${line.name}" /></h2>
                            <p>Đơn giá <fmt:formatNumber value="${line.unitPrice}" pattern="#,##0" /> ₫</p>
                            <p>Thành tiền <strong><fmt:formatNumber value="${line.subtotal}" pattern="#,##0" /> ₫</strong></p>
                            <form id="update-${line.id}" class="cart-form" method="post" action="<c:url value="/cart/update" />">
                                <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                                <input type="hidden" name="lineId" value="${line.id}">
                                <label>Số lượng <input type="number" name="quantity" min="1" max="${maxQuantity}" value="${line.quantity}" required></label>
                                <label>Ghi chú (tùy chọn) <input name="note" maxlength="${maxNoteLength}" value="<c:out value="${line.note}" />"></label>
                            </form>
                            <div class="actions order-actions">
                                <button class="secondary" type="submit" form="update-${line.id}">Lưu thay đổi</button>
                                <form method="post" action="<c:url value="/cart/remove" />">
                                    <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                                    <input type="hidden" name="lineId" value="${line.id}">
                                    <button class="delete" type="submit">Xóa</button>
                                </form>
                            </div>
                        </article>
                    </c:forEach>
                </div>
                <aside class="editor order-panel order-sidebar" aria-label="Tóm tắt giỏ hàng">
                    <p class="order-total"><span>Tổng tiền</span> <strong class="price"><fmt:formatNumber value="${total}" pattern="#,##0" /> ₫</strong></p>
                    <div class="order-options">
                        <a class="button" href="<c:url value="/checkout" />">Kiểm tra đơn hàng</a>
                        <a class="button secondary" href="<c:url value="/menu" />">Xem thực đơn</a>
                    </div>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
