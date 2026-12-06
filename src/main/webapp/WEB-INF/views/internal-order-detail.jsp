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
<body class="${staffWorkspace ? 'staff' : 'admin'}">
<%@ include file="/WEB-INF/views/internal-order-nav.jspf" %>
<main class="shell page internal-order-detail">
    <p><a href="<c:url value="${listPath}" />">← Về danh sách đơn</a></p>
    <h1>Đơn <span class="internal-order-code"><c:out value="${receipt.code}" /></span></h1>
    <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
    <c:set var="processing" value="${receipt.status == 'ORDERED' or receipt.status == 'PREPARING'}" />
    <c:set var="canHandOver" value="${receipt.status == 'READY' and (receipt.method == 'CASH' or receipt.paymentStatus == 'PAID')}" />
    <c:if test="${processing or canHandOver}">
        <section class="editor order-panel work-next" aria-labelledby="next-action">
            <h2 id="next-action">Thao tác tiếp theo</h2>
            <c:choose>
                <c:when test="${processing}">
                    <c:url var="actionUrl" value="${listPath}/${receipt.status == 'ORDERED' ? 'start' : 'ready'}" />
                    <form method="post" action="<c:out value="${actionUrl}" />">
                        <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                        <input type="hidden" name="id" value="${order.summary.id}">
                        <button type="submit">${receipt.status == 'ORDERED' ? 'Bắt đầu chế biến' : 'Đánh dấu sẵn sàng'}</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <form method="post" action="<c:url value="${listPath}/complete" />">
                        <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                        <input type="hidden" name="id" value="${order.summary.id}">
                        <button type="submit">
                            <c:choose>
                                <c:when test="${receipt.method == 'CASH'}">Đã thu đủ <fmt:formatNumber value="${receipt.total}" pattern="#,##0" /> ₫ và bàn giao</c:when>
                                <c:otherwise>Xác nhận đã bàn giao</c:otherwise>
                            </c:choose>
                        </button>
                    </form>
                </c:otherwise>
            </c:choose>
        </section>
    </c:if>
    <%@ include file="/WEB-INF/views/order-summary.jspf" %>
    <c:if test="${receipt.status == 'ORDERED' or receipt.status == 'PREPARING' or receipt.status == 'READY'}">
        <section class="editor order-panel work-cancel" aria-labelledby="cancel-order">
            <h2 id="cancel-order">Hủy đơn</h2>
            <form class="cart-form" method="post" action="<c:url value="${listPath}/cancel" />">
                <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                <input type="hidden" name="id" value="${order.summary.id}">
                <label>Lý do hủy <textarea name="reason" maxlength="${maxCancelReason}" rows="2" required></textarea></label>
                <button class="delete" type="submit">Hủy đơn</button>
            </form>
        </section>
    </c:if>
</main>
</body>
</html>
