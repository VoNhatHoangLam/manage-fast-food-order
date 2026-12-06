package com.fastfood.controller;

import com.fastfood.service.ReportService;
import com.fastfood.service.ReportService.Filter;
import com.fastfood.service.ReportService.Group;
import com.fastfood.service.ReportService.Report;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet({"/admin/dashboard", "/admin/reports", "/admin/reports/export"})
public final class ReportServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        boolean export = path.equals("/admin/reports/export");
        String from = request.getParameter("from");
        String to = request.getParameter("to");
        String group = request.getParameter("group");
        request.setAttribute("reportPath", path);
        request.setAttribute("groups", Group.values());
        Filter filter;
        try {
            filter = Filter.parse(from, to, group, LocalDate.now(ReportService.ZONE));
        } catch (IllegalArgumentException exception) {
            if (export) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("from", from);
            request.setAttribute("to", to);
            request.setAttribute("group", group);
            request.setAttribute("error", "Nhập khoảng ngày hợp lệ và chọn cách nhóm doanh thu.");
            show(request, response);
            return;
        }

        var service = (ReportService) getServletContext().getAttribute(ReportService.class.getName());
        if (service == null) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }
        try {
            var report = service.load(filter);
            if (export) {
                response.setContentType("text/csv");
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                response.setHeader("Content-Disposition", "attachment; filename=bao-cao-" + filter.from()
                        + "-" + filter.to() + ".csv");
                writeCsv(response.getWriter(), filter, report);
                return;
            }
            request.setAttribute("from", filter.from());
            request.setAttribute("to", filter.to());
            request.setAttribute("group", filter.group().name());
            request.setAttribute("report", report);
            show(request, response);
        } catch (SQLException exception) {
            log("Report database operation failed. SQLState=" + exception.getSQLState());
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    private void show(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/admin-report.jsp").forward(request, response);
    }

    static void writeCsv(PrintWriter writer, Filter filter, Report report) {
        writer.print('\uFEFF');
        writer.print("\"Phần\",\"Chỉ số / Nhãn\",\"Số lượng\",\"Số tiền (VND)\"\r\n");
        row(writer, "Bộ lọc", "Từ ngày " + filter.from(), "", "");
        row(writer, "Bộ lọc", "Đến ngày " + filter.to(), "", "");
        row(writer, "Bộ lọc", "Nhóm theo " + filter.group().label(), "", "");
        row(writer, "Bộ lọc", "Múi giờ " + ReportService.ZONE, "", "");
        row(writer, "Tổng quan", "Tổng số khách hàng", report.customers(), "");
        row(writer, "Tổng quan", "Đơn tạo trong kỳ", report.orders(), "");
        row(writer, "Tổng quan", "Doanh thu", "", report.revenue());
        row(writer, "Tổng quan", "Giá trị đơn trung bình", "", report.average());
        for (var item : report.statuses()) {
            row(writer, "Đơn theo trạng thái", item.label(), item.count(), "");
        }
        for (var item : report.timeline()) {
            row(writer, "Doanh thu theo thời gian", item.label(), item.count(), item.amount());
        }
        for (var item : report.categories()) {
            row(writer, "Doanh thu theo danh mục", item.label(), item.count(), item.amount());
        }
        for (var item : report.bestSellers()) {
            row(writer, "Món bán chạy", item.label(), item.count(), item.amount());
        }
    }

    private static void row(PrintWriter writer, String section, String label, Object count, Object amount) {
        writer.print(cell(section) + "," + cell(label) + "," + count + "," + amount + "\r\n");
    }

    private static String cell(String value) {
        String leading = value.stripLeading();
        if (value.startsWith("\t") || value.startsWith("\r") || value.startsWith("\n")
                || !leading.isEmpty() && "=+-@＝＋－＠".indexOf(leading.charAt(0)) >= 0) {
            value = "'" + value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
