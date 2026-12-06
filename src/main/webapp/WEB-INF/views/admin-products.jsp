<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="vi_VN" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý món ăn | Giòn Lửa</title>
    <link rel="stylesheet" href="<c:url value="/assets/catalog.css" />">
</head>
<body class="admin">
<%@ include file="/WEB-INF/views/admin-header.jspf" %>
<main class="shell page">
    <h1>Quản lý món ăn</h1>
    <%@ include file="/WEB-INF/views/catalog-feedback.jspf" %>
    <div class="admin-grid">
        <section>
            <%@ include file="/WEB-INF/views/catalog-filters.jspf" %>
            <c:choose>
                <c:when test="${empty products}"><p class="empty">Không tìm thấy món.</p></c:when>
                <c:otherwise>
                    <div class="table-scroll workspace-table" tabindex="0" role="region" aria-label="Bảng món ăn"><table>
                        <thead><tr><th scope="col">Món ăn</th><th scope="col">Giá</th><th scope="col">Trạng thái</th><th scope="col">Thao tác</th></tr></thead>
                        <tbody>
                        <c:forEach var="product" items="${products}">
                            <tr>
                                <th scope="row"><c:out value="${product.name}" />
                                    <span class="muted table-category"><c:out value="${product.categoryName}" /></span></th>
                                <td class="nowrap"><fmt:formatNumber value="${product.price}" pattern="#,##0" /> ₫</td>
                                <td><span class="status${product.status == 'AVAILABLE' ? ' status-success' : ''}"><c:out value="${product.status.label}" /></span></td>
                                <td><c:url var="editUrl" value="/admin/products"><c:param name="edit" value="${product.id}" /></c:url>
                                        <div class="actions">
                                            <a href="<c:out value="${editUrl}" />#product-editor">Xem / sửa</a>
                                            <form method="post" action="<c:url value="/admin/products" />" onsubmit="return confirm('Xóa món khỏi danh sách đang quản lý?')">
                                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${product.id}">
                                                <button class="delete" type="submit">Xóa</button>
                                            </form>
                                        </div></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table></div>
                </c:otherwise>
            </c:choose>
            <%@ include file="/WEB-INF/views/catalog-pagination.jspf" %>
        </section>
        <section class="editor" id="product-editor">
            <c:set var="posted" value="${param.action == 'save'}" />
            <c:set var="editingId" value="${posted ? param.id : editing.id}" />
            <c:set var="formCategory" value="${posted ? param.categoryId : editing.categoryId}" />
            <c:set var="formStatus" value="${posted ? param.status : (empty editing ? 'AVAILABLE' : editing.status)}" />
            <h2>${empty editingId ? 'Thêm món' : 'Sửa món'}</h2>
            <c:if test="${not empty editing}">
                <c:set var="product" value="${editing}" />
                <c:set var="adminImages" value="${true}" />
                <%@ include file="/WEB-INF/views/product-image.jspf" %>
            </c:if>
            <c:choose>
                <c:when test="${empty categories}"><p>Hãy <a href="<c:url value="/admin/categories" />">tạo danh mục</a> trước khi thêm món.</p></c:when>
                <c:otherwise>
                    <form method="post" enctype="multipart/form-data" action="<c:url value="/admin/products" />">
                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input type="hidden" name="action" value="save">
                <input type="hidden" name="id" value="<c:out value="${editingId}" />">
                        <label>Tên món <input name="name" maxlength="120" required
                            value="<c:out value="${posted ? param.name : editing.name}" />"></label>
                        <label>Danh mục
                            <select name="categoryId" required>
                                <option value="">Chọn danh mục</option>
                                <c:forEach var="category" items="${categories}">
                                    <option value="${category.id}" <c:if test="${category.id == formCategory}">selected</c:if>>
                                        <c:out value="${category.name}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </label>
                        <label>Giá bán (VND) <input name="price" inputmode="numeric" pattern="[0-9]{1,12}"
                            maxlength="12" required value="<c:out value="${posted ? param.price : editing.price}" />"></label>
                        <label>Trạng thái
                            <select name="status" required>
                                <c:forEach var="status" items="${statuses}">
                                    <option value="${status}" <c:if test="${status.toString() == formStatus.toString()}">selected</c:if>>
                                        <c:out value="${status.label}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </label>
                        <label>Mô tả <textarea name="description" rows="3" maxlength="2000"><c:out
                            value="${posted ? param.description : editing.description}" /></textarea></label>
                        <fieldset>
                            <legend>Ảnh chính</legend>
                            <label>Tải ảnh lên <input type="file" name="image" accept="image/jpeg,image/png"></label>
                            <label>Hoặc nhập URL mới <input type="url" name="imageUrl" maxlength="2048"
                                value="<c:out value="${posted ? param.imageUrl : ''}" />"></label>
                            <p class="muted">JPEG hoặc PNG, tối đa 5 MiB và 4.096 pixel mỗi chiều.</p>
                            <c:if test="${not empty editingId}">
                                <label class="check"><input type="checkbox" name="removeImage" value="yes"
                                    <c:if test="${posted and param.removeImage == 'yes'}">checked</c:if>> Bỏ ảnh hiện tại</label>
                            </c:if>
                        </fieldset>
                        <div class="actions">
                    <button type="submit">Lưu món</button>
                    <c:if test="${not empty editingId}"><a href="<c:url value="/admin/products" />">Hủy sửa</a></c:if>
                </div>
                    </form>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>
</body>
</html>
