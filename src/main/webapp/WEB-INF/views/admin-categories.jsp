<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý danh mục | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body class="admin">
<%@ include file="/WEB-INF/views/admin-header.jspf" %>
<main class="shell page">
    <h1>Quản lý danh mục</h1>
    <%@ include file="/WEB-INF/views/catalog-feedback.jspf" %>
    <div class="admin-grid">
        <section>
            <form method="get" action="<c:url value="/admin/categories" />" class="filters workspace-filters">
                <label>Tên danh mục <input name="q" maxlength="120" value="<c:out value="${param.q}" />"></label>
                <button type="submit">Tìm danh mục</button>
            </form>
            <c:choose>
                <c:when test="${empty categories}"><p class="empty">Không tìm thấy danh mục.</p></c:when>
                <c:otherwise>
                    <div class="table-scroll workspace-table" tabindex="0" role="region" aria-label="Bảng danh mục món"><table>
                        <thead><tr><th scope="col">Tên</th><th scope="col">Mô tả</th><th scope="col">Thao tác</th></tr></thead>
                        <tbody>
                        <c:forEach var="category" items="${categories}">
                            <tr>
                                <th scope="row"><c:out value="${category.name}" /></th>
                                <td><c:out value="${category.description}" /></td>
                                <td><c:url var="editUrl" value="/admin/categories"><c:param name="edit" value="${category.id}" /></c:url>
                                        <div class="actions">
                                            <a href="<c:out value="${editUrl}" />#category-editor">Xem / sửa</a>
                                            <form method="post" action="<c:url value="/admin/categories" />" onsubmit="return confirm('Xóa danh mục này?')">
                                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${category.id}">
                                                <button class="delete" type="submit">Xóa</button>
                                            </form>
                                        </div></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table></div>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="editor" id="category-editor">
            <c:set var="posted" value="${param.action == 'save'}" />
            <c:set var="editingId" value="${posted ? param.id : editing.id}" />
            <h2>${empty editingId ? 'Thêm danh mục' : 'Sửa danh mục'}</h2>
            <form method="post" action="<c:url value="/admin/categories" />">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input type="hidden" name="action" value="save">
                <input type="hidden" name="id" value="<c:out value="${editingId}" />">
                <label>Tên danh mục <input name="name" maxlength="100" required
                    value="<c:out value="${posted ? param.name : editing.name}" />"></label>
                <label>Mô tả <textarea name="description" rows="3" maxlength="500"><c:out
                    value="${posted ? param.description : editing.description}" /></textarea></label>
                <div class="actions">
                    <button type="submit">Lưu danh mục</button>
                    <c:if test="${not empty editingId}"><a href="<c:url value="/admin/categories" />">Hủy sửa</a></c:if>
                </div>
            </form>
        </section>
    </div>
</main>
</body>
</html>
