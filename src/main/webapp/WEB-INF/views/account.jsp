<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Tài khoản | Fast Food</title>
</head>
<body>
<main>
    <c:choose>
        <c:when test="${currentRole == 'ADMIN'}"><h1>Khu vực quản trị</h1></c:when>
        <c:when test="${currentRole == 'STAFF'}"><h1>Khu vực nhân viên</h1></c:when>
        <c:otherwise><h1>Tài khoản của bạn</h1></c:otherwise>
    </c:choose>
    <p><a href="<c:url value="/account/profile" />">Hồ sơ cá nhân</a></p>
    <p><a href="<c:url value="/account/password" />">Đổi mật khẩu</a></p>
    <p><a href="<c:url value="/" />">Trang chủ</a></p>
    <%@ include file="/WEB-INF/views/logout.jspf" %>
</main>
</body>
</html>
