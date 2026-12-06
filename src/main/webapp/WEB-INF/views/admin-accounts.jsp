<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${employees ? 'Nhân viên' : 'Khách hàng'} | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body class="admin">
<%@ include file="/WEB-INF/views/admin-header.jspf" %>
<main class="shell page">
    <h1>${employees ? 'Nhân viên' : 'Khách hàng'}</h1>
    <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
    <c:if test="${employees and param.saved == '1'}"><p class="notice success" role="status">Đã tạo tài khoản nhân viên.</p></c:if>
    <c:url var="listUrl" value="${listPath}" />
    <div class="${employees ? 'admin-grid' : ''}">
        <section aria-label="Danh sách tài khoản">
            <form method="get" action="<c:out value="${listUrl}" />" class="filters workspace-filters">
                <label>Tên đăng nhập, họ tên hoặc điện thoại
                    <input type="search" name="q" maxlength="100" value="<c:out value="${query}" />">
                </label>
                <button type="submit">Tìm kiếm</button>
            </form>
            <c:choose>
                <c:when test="${empty accounts}"><p class="empty">Không tìm thấy tài khoản.</p></c:when>
                <c:otherwise>
                    <div class="table-scroll workspace-table" tabindex="0" role="region" aria-label="Bảng tài khoản">
                        <table>
                            <thead><tr><th scope="col">Tên đăng nhập</th><th scope="col">Họ tên</th>
                                <th scope="col">Điện thoại</th><c:if test="${employees}"><th scope="col">Vai trò</th></c:if>
                                <th scope="col">Trạng thái</th></tr></thead>
                            <tbody>
                            <c:forEach var="account" items="${accounts}">
                                <c:url var="detailUrl" value="${listPath}/detail"><c:param name="id" value="${account.id}" /></c:url>
                                <tr>
                                    <th scope="row"><a href="<c:out value="${detailUrl}" />"><c:out value="${account.username}" /></a></th>
                                    <td><c:out value="${account.fullName}" /></td>
                                    <td><c:out value="${account.phone}" /></td>
                                    <c:if test="${employees}"><td>${account.role == 'ADMIN' ? 'Quản trị' : 'Nhân viên'}</td></c:if>
                                    <td><span class="status ${account.locked ? 'status-danger' : 'status-success'}">${account.locked ? 'Đã khóa' : 'Hoạt động'}</span></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
            <c:if test="${pageNumber > 1 or hasNext}">
                <nav class="pages" aria-label="Phân trang">
                    <c:if test="${pageNumber > 1}">
                        <c:url var="previous" value="${listPath}">
                            <c:param name="q" value="${query}" /><c:param name="page" value="${pageNumber - 1}" />
                        </c:url>
                        <a class="button secondary" href="<c:out value="${previous}" />">Trang trước</a>
                    </c:if>
                    <span>Trang ${pageNumber}</span>
                    <c:if test="${hasNext}">
                        <c:url var="next" value="${listPath}">
                            <c:param name="q" value="${query}" /><c:param name="page" value="${pageNumber + 1}" />
                        </c:url>
                        <a class="button secondary" href="<c:out value="${next}" />">Trang sau</a>
                    </c:if>
                </nav>
            </c:if>
        </section>
        <c:if test="${employees}">
            <section class="editor">
                <h2>Tạo tài khoản nhân viên</h2>
                <form method="post" action="<c:out value="${listUrl}" />">
                    <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                    <label>Tên đăng nhập <input name="username" autocomplete="off" minlength="3" maxlength="32" required></label>
                    <label>Họ tên <input name="fullName" maxlength="100" required></label>
                    <label>Số điện thoại <input name="phone" type="tel" maxlength="16" required></label>
                    <label>Mật khẩu <input name="password" type="password" autocomplete="new-password" minlength="8" required></label>
                    <label>Xác nhận mật khẩu <input name="confirmation" type="password" autocomplete="new-password" required></label>
                    <p>Tên đăng nhập dùng chữ cái ASCII, chữ số hoặc dấu gạch dưới. Mật khẩu từ 8 ký tự, tối đa 72 byte UTF-8.</p>
                    <div class="actions"><button type="submit">Tạo nhân viên</button></div>
                </form>
            </section>
        </c:if>
    </div>
</main>
</body>
</html>
