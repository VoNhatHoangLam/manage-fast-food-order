<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${staffWorkspace ? 'Đơn tại quầy' : 'Quản lý đơn hàng'} | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body class="${staffWorkspace ? 'staff' : 'admin'}">
<%@ include file="/WEB-INF/views/internal-order-nav.jspf" %>
<main class="shell page">
    <h1>${staffWorkspace ? 'Đơn tại quầy' : 'Quản lý đơn hàng'}</h1>
    <form class="filters" method="get" action="<c:url value="${listPath}" />">
        <label>Mã đơn <input type="search" name="q" maxlength="19" value="<c:out value="${code}" />"></label>
        <label>Trạng thái
            <select name="status">
                <option value="">Tất cả</option>
                <option value="ORDERED" ${selectedStatus == 'ORDERED' ? 'selected' : ''}>Đã đặt</option>
                <option value="PREPARING" ${selectedStatus == 'PREPARING' ? 'selected' : ''}>Đang chế biến</option>
                <option value="READY" ${selectedStatus == 'READY' ? 'selected' : ''}>Sẵn sàng nhận</option>
                <option value="COMPLETED" ${selectedStatus == 'COMPLETED' ? 'selected' : ''}>Đã hoàn thành</option>
                <option value="CANCELLED" ${selectedStatus == 'CANCELLED' ? 'selected' : ''}>Đã hủy</option>
            </select>
        </label>
        <button type="submit">Tìm đơn</button>
        <c:if test="${not empty code or not empty selectedStatus}">
            <a class="button secondary" href="<c:url value="${listPath}" />">Xóa bộ lọc</a>
        </c:if>
    </form>
    <c:choose>
        <c:when test="${empty orders}"><p class="notice">Không có đơn hàng trên trang này.</p></c:when>
        <c:otherwise>
            <div class="table-scroll" tabindex="0" role="region" aria-label="Danh sách đơn hàng">
                <table>
                    <thead><tr><th scope="col">Mã đơn</th><th scope="col">Thời gian đặt</th><th scope="col">Trạng thái</th><th scope="col">Thanh toán</th><th scope="col">Tổng tiền</th></tr></thead>
                    <tbody>
                        <c:forEach var="order" items="${orders}">
                            <c:url var="detailUrl" value="${listPath}/detail"><c:param name="id" value="${order.id}" /></c:url>
                            <tr>
                                <th scope="row"><a class="nowrap" href="<c:out value="${detailUrl}" />"><c:out value="${order.receipt.code}" /></a></th>
                                <td><fmt:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy HH:mm" timeZone="Asia/Ho_Chi_Minh" /></td>
                                <td><span class="status"><c:out value="${order.receipt.statusLabel}" /></span></td>
                                <td><c:out value="${order.receipt.method.label}" /> · <c:out value="${order.receipt.paymentStatusLabel}" /></td>
                                <td class="nowrap"><fmt:formatNumber value="${order.receipt.total}" pattern="#,##0" /> ₫</td>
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
                    <c:param name="q" value="${code}" /><c:param name="status" value="${selectedStatus}" />
                    <c:param name="page" value="${pageNumber - 1}" />
                </c:url>
                <a class="button secondary" href="<c:out value="${previous}" />">Trang trước</a>
            </c:if>
            <span>Trang ${pageNumber}</span>
            <c:if test="${hasNext}">
                <c:url var="next" value="${listPath}">
                    <c:param name="q" value="${code}" /><c:param name="status" value="${selectedStatus}" />
                    <c:param name="page" value="${pageNumber + 1}" />
                </c:url>
                <a class="button secondary" href="<c:out value="${next}" />">Trang sau</a>
            </c:if>
        </nav>
    </c:if>
</main>
</body>
</html>
