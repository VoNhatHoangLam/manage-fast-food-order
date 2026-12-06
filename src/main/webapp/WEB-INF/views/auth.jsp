<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${registration ? 'Đăng ký' : 'Đăng nhập'} | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body>
<main class="shell account-page auth-page">
    <div class="account-panel">
        <a class="brand" href="<c:url value="/" />" aria-label="Giòn Lửa, trang chủ">Giòn Lửa</a>
        <h1>${registration ? 'Đăng ký' : 'Đăng nhập'}</h1>
        <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
        <c:if test="${not registration and param.registered == '1'}">
            <p class="notice success" role="status">Đăng ký thành công. Bạn có thể đăng nhập.</p>
        </c:if>
        <c:if test="${not registration and param.passwordChanged == '1'}">
            <p class="notice success" role="status">Đã đổi mật khẩu. Hãy đăng nhập lại bằng mật khẩu mới.</p>
        </c:if>
        <c:url var="action" value="${registration ? '/register' : '/login'}" />
        <form class="account-form" method="post" action="${action}">
            <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
            <label>Tên đăng nhập <input name="username" autocomplete="username" maxlength="32"
                    <c:if test="${registration}">aria-describedby="username-help"</c:if>
                    required value="<c:out value="${param.username}" />"></label>
            <c:if test="${registration}">
                <p class="account-help" id="username-help">Dùng 3–32 chữ cái ASCII, chữ số hoặc dấu gạch dưới.</p>
                <label>Họ tên <input name="fullName" autocomplete="name" maxlength="100"
                        required value="<c:out value="${param.fullName}" />"></label>
                <label>Số điện thoại <input type="tel" name="phone" autocomplete="tel" maxlength="16"
                        required value="<c:out value="${param.phone}" />"></label>
            </c:if>
            <label>Mật khẩu <input type="password" name="password"
                    <c:if test="${registration}">aria-describedby="password-help"</c:if>
                    autocomplete="${registration ? 'new-password' : 'current-password'}" required></label>
            <c:if test="${registration}">
                <p class="account-help" id="password-help">Mật khẩu tối thiểu 8 ký tự, tối đa 72 byte UTF-8.</p>
                <label>Nhập lại mật khẩu <input type="password" name="confirmation"
                        autocomplete="new-password" required></label>
            </c:if>
            <button type="submit">${registration ? 'Đăng ký' : 'Đăng nhập'}</button>
        </form>
        <c:url var="alternate" value="${registration ? '/login' : '/register'}" />
        <div class="account-footer">
            <p>${registration ? 'Đã có tài khoản?' : 'Chưa có tài khoản?'}
                <a href="${alternate}">${registration ? 'Đăng nhập' : 'Đăng ký'}</a></p>
        </div>
    </div>
</main>
</body>
</html>
