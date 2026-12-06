<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Fast Food</title>
</head>
<body>
<main>
    <h1>Fast Food</h1>
    <c:choose>
        <c:when test="${not empty currentRole}">
            <c:set var="accountPath" value="${currentRole == 'ADMIN' ? '/admin' : (currentRole == 'STAFF' ? '/staff' : '/account')}" />
            <p><a href="<c:url value="${accountPath}" />">Tài khoản</a></p>
            <%@ include file="/WEB-INF/views/logout.jspf" %>
        </c:when>
        <c:otherwise>
            <p><a href="<c:url value="/login" />">Đăng nhập</a>
                <a href="<c:url value="/register" />">Đăng ký</a></p>
        </c:otherwise>
    </c:choose>
    <c:choose>
        <c:when test="${databaseAvailable}">
            <p>Kết nối MariaDB thành công.</p>
        </c:when>
        <c:otherwise>
            <p>Chưa kết nối được MariaDB.</p>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
