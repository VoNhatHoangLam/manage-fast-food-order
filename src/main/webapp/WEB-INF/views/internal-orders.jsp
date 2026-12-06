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
    <c:set var="orderFilters" value="${[['', 'Tất cả'], ['ORDERED', 'Đã đặt'], ['PREPARING', 'Đang chế biến'], ['READY', 'Sẵn sàng nhận'], ['COMPLETED', 'Đã hoàn thành'], ['CANCELLED', 'Đã hủy']]}" />
    <c:set var="activeStatus" value="${empty selectedStatus ? '' : selectedStatus}" />
    <form class="filters workspace-filters" method="get" action="<c:url value="${listPath}" />">
        <label>Mã đơn <input type="search" name="q" maxlength="19" value="<c:out value="${code}" />"></label>
        <c:choose>
            <c:when test="${staffWorkspace}">
                <input type="hidden" name="status" value="<c:out value="${activeStatus}" />">
            </c:when>
            <c:otherwise>
                <label>Trạng thái
                    <select name="status">
                        <c:forEach var="filter" items="${orderFilters}">
                            <option value="${filter[0]}" ${activeStatus == filter[0] ? 'selected' : ''}>${filter[1]}</option>
                        </c:forEach>
                    </select>
                </label>
            </c:otherwise>
        </c:choose>
        <button type="submit">Tìm đơn</button>
        <c:if test="${not empty code or not empty selectedStatus}">
            <a class="button secondary" href="<c:url value="${listPath}" />">Xóa bộ lọc</a>
        </c:if>
    </form>
    <c:if test="${staffWorkspace}">
        <nav class="order-filters" aria-label="Lọc trạng thái đơn">
            <c:forEach var="filter" items="${orderFilters}">
                <c:url var="statusUrl" value="${listPath}">
                    <c:param name="q" value="${code}" />
                    <c:param name="status" value="${filter[0]}" />
                </c:url>
                <a class="button secondary" href="<c:out value="${statusUrl}" />"
                    <c:if test="${activeStatus == filter[0]}">aria-current="page"</c:if>>${filter[1]}</a>
            </c:forEach>
        </nav>
    </c:if>
    <c:choose>
        <c:when test="${empty orders}"><p class="empty">Không có đơn hàng phù hợp.</p></c:when>
        <c:otherwise>
            <div class="table-scroll workspace-table orders-table" tabindex="0" role="region" aria-label="Danh sách đơn hàng">
                <table>
                    <thead><tr><th scope="col">Mã đơn</th><th scope="col">Trạng thái</th><th scope="col">Thời gian đặt</th><th scope="col">Thanh toán</th><th scope="col">Tổng tiền</th></tr></thead>
                    <tbody>
                        <c:forEach var="order" items="${orders}">
                            <c:url var="detailUrl" value="${listPath}/detail"><c:param name="id" value="${order.id}" /></c:url>
                            <tr>
                                <th scope="row"><a class="nowrap" href="<c:out value="${detailUrl}" />"><c:out value="${order.receipt.code}" /></a></th>
                                <td><span class="status" data-status="${order.receipt.status}"><c:out value="${order.receipt.statusLabel}" /></span></td>
                                <td class="nowrap"><fmt:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy HH:mm" timeZone="Asia/Ho_Chi_Minh" /></td>
                                <td><c:out value="${order.receipt.method.label}" /><span class="table-category muted"><c:out value="${order.receipt.paymentStatusLabel}" /></span></td>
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
