<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Tài khoản | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<main class="shell account-page">
    <div class="account-panel">
        <a class="brand" href="<c:url value="/" />" aria-label="Giòn Lửa, trang chủ">Giòn Lửa</a>
        <c:choose>
            <c:when test="${currentRole == 'ADMIN'}"><h1>Khu vực quản trị</h1></c:when>
            <c:when test="${currentRole == 'STAFF'}"><h1>Khu vực nhân viên</h1></c:when>
            <c:otherwise><h1>Tài khoản của bạn</h1></c:otherwise>
        </c:choose>
        <nav class="actions" aria-label="Tài khoản">
            <a class="button secondary" href="<c:url value="/account/profile" />">Hồ sơ cá nhân</a>
            <a class="button secondary" href="<c:url value="/account/password" />">Đổi mật khẩu</a>
        </nav>
        <div class="account-footer">
            <%@ include file="/WEB-INF/views/logout.jspf" %>
        </div>
    </div>
</main>
</body>
</html>
