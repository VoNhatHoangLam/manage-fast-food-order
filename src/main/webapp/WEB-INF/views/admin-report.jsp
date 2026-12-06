<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Thống kê bán hàng | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body class="admin">
<%@ include file="/WEB-INF/views/admin-header.jspf" %>
<main class="shell page">
    <h1>Thống kê bán hàng</h1>
    <p class="muted">Giờ Việt Nam. Đơn hàng tính theo ngày tạo. Doanh thu tính theo ngày hoàn thành của đơn đã thanh toán.</p>
    <form class="filters workspace-filters" method="get" action="<c:url value="${reportPath}" />">
        <label>Từ ngày <input type="date" name="from" value="<c:out value="${from}" />" required></label>
        <label>Đến ngày <input type="date" name="to" value="<c:out value="${to}" />" required></label>
        <label>Nhóm doanh thu theo
            <select name="group">
                <c:forEach var="option" items="${groups}">
                    <option value="${option.name()}" ${option.name() == group ? 'selected' : ''}>${option.label()}</option>
                </c:forEach>
            </select>
        </label>
        <button type="submit">Áp dụng</button>
        <c:if test="${not empty report}">
            <c:url var="exportUrl" value="/admin/reports/export">
                <c:param name="from" value="${from}" />
                <c:param name="to" value="${to}" />
                <c:param name="group" value="${group}" />
            </c:url>
            <a class="button secondary" href="<c:out value="${exportUrl}" />">Tải CSV</a>
        </c:if>
    </form>
    <c:if test="${not empty error}"><p class="notice error" role="alert"><c:out value="${error}" /></p></c:if>
    <c:if test="${not empty report}">
        <dl class="report-metrics">
            <div class="editor report-revenue"><dt>Doanh thu</dt><dd><fmt:formatNumber value="${report.revenue()}" /> ₫</dd></div>
            <div class="editor"><dt>Đơn tạo trong kỳ</dt><dd><fmt:formatNumber value="${report.orders()}" /></dd></div>
            <div class="editor"><dt>Tổng số khách hàng</dt><dd><fmt:formatNumber value="${report.customers()}" /></dd></div>
            <div class="editor"><dt>Giá trị đơn trung bình</dt><dd><fmt:formatNumber value="${report.average()}" /> ₫</dd></div>
        </dl>
        <div class="report-panels">
            <c:forEach var="chart" items="${['timeline', 'categories']}">
                <c:set var="timeChart" value="${chart == 'timeline'}" />
                <c:set var="rows" value="${timeChart ? report.timeline() : report.categories()}" />
                <c:set var="peak" value="${report.largestAmount(rows)}" />
                <section class="editor" aria-labelledby="${chart}-heading">
                    <h2 id="${chart}-heading">${timeChart ? 'Doanh thu theo thời gian' : 'Doanh thu theo danh mục lúc bán'}</h2>
                    <c:choose>
                        <c:when test="${empty rows}"><p class="muted">Chưa có doanh thu trong kỳ.</p></c:when>
                        <c:otherwise>
                            <ul class="report-bars">
                                <c:forEach var="item" items="${rows}">
                                    <li>
                                        <div><span><c:out value="${item.label()}" /></span><strong><fmt:formatNumber value="${item.amount()}" /> ₫</strong></div>
                                        <meter aria-hidden="true" max="${peak}" value="${item.amount()}"></meter>
                                        <small class="muted"><fmt:formatNumber value="${item.count()}" /> ${timeChart ? 'đơn' : 'phần'}</small>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:forEach>
            <section class="editor" aria-labelledby="status-heading">
                <h2 id="status-heading">Đơn theo trạng thái</h2>
                <dl class="report-statuses">
                    <c:forEach var="item" items="${report.statuses()}">
                        <div><dt><c:out value="${item.label()}" /></dt><dd><fmt:formatNumber value="${item.count()}" /></dd></div>
                    </c:forEach>
                </dl>
            </section>
            <section class="editor" aria-labelledby="bestsellers-heading">
                <h2 id="bestsellers-heading">Món bán chạy</h2>
                <c:choose>
                    <c:when test="${empty report.bestSellers()}"><p class="muted">Chưa có món bán trong kỳ.</p></c:when>
                    <c:otherwise>
                        <div class="table-scroll workspace-table" tabindex="0" role="region" aria-label="Bảng món bán chạy"><table>
                            <thead><tr><th scope="col">Món</th><th scope="col">Số phần</th><th scope="col">Doanh thu</th></tr></thead>
                            <tbody>
                                <c:forEach var="item" items="${report.bestSellers()}">
                                    <tr><th scope="row"><c:out value="${item.label()}" /></th><td><fmt:formatNumber value="${item.count()}" /></td><td><fmt:formatNumber value="${item.amount()}" /> ₫</td></tr>
                                </c:forEach>
                            </tbody>
                        </table></div>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>
    </c:if>
</main>
</body>
</html>
