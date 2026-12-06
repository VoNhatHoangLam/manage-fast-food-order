<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${employees ? 'Chi tiết nhân viên' : 'Chi tiết khách hàng'} | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body class="admin">
<%@ include file="/WEB-INF/views/admin-header.jspf" %>
<main class="shell page admin-account">
    <p><a href="<c:url value="${listPath}" />">Quay lại danh sách ${employees ? 'nhân viên' : 'khách hàng'}</a></p>
    <h1><c:out value="${managed.fullName}" /></h1>
    <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
    <c:if test="${param.saved == '1' and empty error}"><p class="notice success" role="status">Đã cập nhật tài khoản.</p></c:if>
    <c:url var="detailUrl" value="${listPath}/detail"><c:param name="id" value="${managed.id}" /></c:url>
    <section class="editor">
        <h2>Tài khoản</h2>
        <dl class="account-facts">
            <div><dt>Tên đăng nhập</dt><dd><c:out value="${managed.username}" /></dd></div>
            <div><dt>Điện thoại</dt><dd><c:out value="${managed.phone}" /></dd></div>
            <c:if test="${employees}"><div><dt>Vai trò</dt><dd>${managed.role == 'ADMIN' ? 'Quản trị' : 'Nhân viên'}</dd></div></c:if>
            <div><dt>Trạng thái</dt><dd><span class="status ${managed.locked ? 'status-danger' : 'status-success'}">${managed.locked ? 'Đã khóa' : 'Hoạt động'}</span></dd></div>
        </dl>
        <c:if test="${managed.id != actorId}">
            <form method="post" action="<c:out value="${detailUrl}" />">
                <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                <div class="actions">
                    <button type="submit" class="${managed.locked ? 'secondary' : 'delete'}" name="action" value="${managed.locked ? 'UNLOCK' : 'LOCK'}">
                        ${managed.locked ? 'Mở khóa tài khoản' : 'Khóa tài khoản'}
                    </button>
                    <c:if test="${employees}">
                        <button type="submit" class="secondary" name="action" value="${managed.role == 'ADMIN' ? 'TO_STAFF' : 'TO_ADMIN'}">
                            ${managed.role == 'ADMIN' ? 'Đổi thành nhân viên' : 'Đổi thành quản trị'}
                        </button>
                    </c:if>
                </div>
            </form>
        </c:if>
    </section>
    <c:choose>
        <c:when test="${employees}">
            <div class="admin-grid">
                <section class="editor">
                    <h2>Sửa thông tin</h2>
                    <form method="post" action="<c:out value="${detailUrl}" />">
                        <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                        <label>Họ tên <input name="fullName" maxlength="100" required value="<c:out value="${managed.fullName}" />"></label>
                        <label>Số điện thoại <input name="phone" type="tel" maxlength="16" required value="<c:out value="${managed.phone}" />"></label>
                        <div class="actions"><button type="submit" name="action" value="EDIT">Lưu thông tin</button></div>
                    </form>
                </section>
                <section class="editor">
                    <h2>Đặt lại mật khẩu</h2>
                    <p>Tài khoản sẽ đăng nhập bằng mật khẩu tạm và phải đổi mật khẩu trước khi tiếp tục.</p>
                    <form method="post" action="<c:out value="${detailUrl}" />">
                        <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />">
                        <label>Mật khẩu tạm <input name="password" type="password" autocomplete="new-password" minlength="8" required></label>
                        <label>Xác nhận mật khẩu tạm <input name="confirmation" type="password" autocomplete="new-password" required></label>
                        <div class="actions"><button type="submit" name="action" value="RESET">Đặt lại mật khẩu</button></div>
                    </form>
                </section>
            </div>
        </c:when>
        <c:otherwise>
            <section class="editor">
                <h2>Lịch sử mua hàng</h2>
                <c:choose>
                    <c:when test="${empty orders}"><p>Khách hàng chưa có đơn hàng.</p></c:when>
                    <c:otherwise>
                        <div class="table-scroll workspace-table" tabindex="0" role="region" aria-label="Bảng lịch sử mua hàng">
                            <table>
                                <thead><tr><th scope="col">Mã đơn</th><th scope="col">Ngày đặt</th><th scope="col">Trạng thái</th>
                                    <th scope="col">Thanh toán</th><th scope="col">Tổng tiền</th></tr></thead>
                                <tbody>
                                <c:forEach var="order" items="${orders}">
                                    <c:url var="orderUrl" value="/admin/orders/detail"><c:param name="id" value="${order.id}" /></c:url>
                                    <tr>
                                        <th scope="row"><a href="<c:out value="${orderUrl}" />"><c:out value="${order.receipt.code}" /></a></th>
                                        <td><fmt:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy HH:mm" timeZone="Asia/Ho_Chi_Minh" /></td>
                                        <td><span class="status" data-status="${order.receipt.status}"><c:out value="${order.receipt.statusLabel}" /></span></td>
                                        <td><c:out value="${order.receipt.paymentStatusLabel}" /></td>
                                        <td><fmt:formatNumber value="${order.receipt.total}" pattern="#,##0" /> ₫</td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
