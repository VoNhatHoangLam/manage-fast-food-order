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
<main class="shell page">
    <p><a href="<c:url value="${listPath}" />">← Về danh sách đơn</a></p>
    <h1>Đơn <c:out value="${receipt.code}" /></h1>
    <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
    <c:if test="${receipt.status == 'ORDERED' or receipt.status == 'PREPARING'}">
        <c:url var="actionUrl" value="${listPath}/${receipt.status == 'ORDERED' ? 'start' : 'ready'}" />
        <form class="order-action" method="post" action="<c:out value="${actionUrl}" />">
            <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
            <input type="hidden" name="id" value="${order.summary.id}">
            <button type="submit">${receipt.status == 'ORDERED' ? 'Bắt đầu chế biến' : 'Đánh dấu sẵn sàng'}</button>
        </form>
    </c:if>
    <%@ include file="/WEB-INF/views/order-summary.jspf" %>
</main>
</body>
</html>
