<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Lỗi | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<main class="shell account-page">
    <div class="account-panel">
        <p class="brand">Giòn Lửa</p>
        <c:set var="status" value="${requestScope['javax.servlet.error.status_code']}" />
        <c:choose>
            <c:when test="${status == 403}"><h1>Bạn không có quyền truy cập trang này</h1></c:when>
            <c:when test="${status == 404}"><h1>Không tìm thấy trang</h1></c:when>
            <c:otherwise><h1>Ứng dụng gặp lỗi</h1></c:otherwise>
        </c:choose>
        <c:url var="homeUrl" value="/" />
        <a class="button" href="<c:out value="${homeUrl}" />">Về trang chủ</a>
    </div>
</main>
</body>
</html>
