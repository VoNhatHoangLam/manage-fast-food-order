<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${passwordPage ? 'Đổi mật khẩu' : 'Hồ sơ cá nhân'} | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<c:if test="${not mustChangePassword}">
    <%@ include file="/WEB-INF/views/public-header.jspf" %>
</c:if>
<main class="shell account-page">
    <div class="account-panel">
        <h1>${passwordPage ? 'Đổi mật khẩu' : 'Hồ sơ cá nhân'}</h1>
        <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
        <c:if test="${not passwordPage and param.saved == '1'}"><p class="notice success" role="status">Đã lưu hồ sơ.</p></c:if>
        <c:if test="${mustChangePassword}"><p class="notice">Đổi mật khẩu tạm để tiếp tục sử dụng tài khoản.</p></c:if>
        <c:url var="savePath" value="${passwordPage ? '/account/password' : '/account/profile'}" />
        <form class="account-form" method="post" action="<c:out value="${savePath}" />">
            <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
            <c:choose>
                <c:when test="${passwordPage}">
                    <label>Mật khẩu hiện tại <input name="currentPassword" type="password" autocomplete="current-password" required></label>
                    <label>Mật khẩu mới <input name="password" type="password" autocomplete="new-password" minlength="8" aria-describedby="password-help" required></label>
                    <p class="account-help" id="password-help">Mật khẩu tối thiểu 8 ký tự, tối đa 72 byte UTF-8.</p>
                    <label>Xác nhận mật khẩu mới <input name="confirmation" type="password" autocomplete="new-password" required></label>
                </c:when>
                <c:otherwise>
                    <p>Tên đăng nhập <strong><c:out value="${profile.username}" /></strong></p>
                    <label>Họ tên <input name="fullName" autocomplete="name" maxlength="100" required
                                         value="<c:out value="${profile.fullName}" />"></label>
                    <label>Số điện thoại <input type="tel" name="phone" autocomplete="tel" maxlength="16" required
                                               value="<c:out value="${profile.phone}" />"></label>
                </c:otherwise>
            </c:choose>
            <div class="actions"><button type="submit">${passwordPage ? 'Đổi mật khẩu' : 'Lưu hồ sơ'}</button></div>
        </form>
        <div class="account-footer">
            <c:choose>
                <c:when test="${mustChangePassword}"><%@ include file="/WEB-INF/views/logout.jspf" %></c:when>
                <c:when test="${passwordPage}"><p><a href="<c:url value="/account/profile" />">Hồ sơ cá nhân</a></p></c:when>
                <c:otherwise><p><a href="<c:url value="/account/password" />">Đổi mật khẩu</a></p></c:otherwise>
            </c:choose>
        </div>
    </div>
</main>
</body>
</html>
