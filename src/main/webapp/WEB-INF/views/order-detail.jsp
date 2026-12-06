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
<main class="shell page">
    <p><a href="<c:url value="/orders" />">← Về đơn hàng của tôi</a></p>
    <h1>Đơn <c:out value="${receipt.code}" /></h1>
    <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
    <div class="editor cart-line">
        <p><span class="status"><c:out value="${receipt.statusLabel}" /></span></p>
        <p>Đặt lúc <fmt:formatDate value="${order.summary.createdAt}" pattern="dd/MM/yyyy HH:mm" timeZone="Asia/Ho_Chi_Minh" /></p>
        <c:if test="${not empty order.cancelledAt}">
            <p>Hủy lúc <fmt:formatDate value="${order.cancelledAt}" pattern="dd/MM/yyyy HH:mm" timeZone="Asia/Ho_Chi_Minh" /></p>
        </c:if>
        <p>Người đặt <c:out value="${order.customerName}" /> · <c:out value="${order.customerPhone}" /></p>
        <p>Thanh toán <c:out value="${receipt.method.label}" /> · <c:out value="${receipt.paymentStatusLabel}" /></p>
    </div>
    <section aria-labelledby="order-items">
        <h2 id="order-items">Món đã đặt</h2>
        <div class="table-scroll">
            <table>
                <thead><tr><th scope="col">Món</th><th scope="col">Đơn giá</th><th scope="col">Số lượng</th><th scope="col">Thành tiền</th></tr></thead>
                <tbody>
                    <c:forEach var="item" items="${order.items}">
                        <tr>
                            <th scope="row"><c:out value="${item.name}" />
                                <span class="table-category muted"><c:out value="${item.categoryName}" /></span>
                                <c:if test="${not empty item.note}">
                                    <span class="table-category">Ghi chú: <c:out value="${item.note}" /></span>
                                </c:if>
                            </th>
                            <td class="nowrap"><fmt:formatNumber value="${item.unitPrice}" pattern="#,##0" /> ₫</td>
                            <td>${item.quantity}</td>
                            <td class="nowrap"><fmt:formatNumber value="${item.subtotal}" pattern="#,##0" /> ₫</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
        <p class="price cart-line">Tổng tiền <fmt:formatNumber value="${receipt.total}" pattern="#,##0" /> ₫</p>
    </section>
    <c:if test="${receipt.status == 'ORDERED'}">
        <form class="cart-form" method="post" action="<c:url value="/orders/cancel" />">
            <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
            <input type="hidden" name="id" value="${order.summary.id}">
            <label>Lý do hủy (tùy chọn) <textarea name="reason" maxlength="${maxCancelReason}" rows="2"></textarea></label>
            <button class="delete" type="submit">Hủy đơn</button>
        </form>
    </c:if>
</main>
</body>
</html>
