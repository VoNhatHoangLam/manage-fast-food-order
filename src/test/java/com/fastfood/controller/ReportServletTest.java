package com.fastfood.controller;

import com.fastfood.dao.ReportDao.Row;
import com.fastfood.service.ReportService.Filter;
import com.fastfood.service.ReportService.Group;
import com.fastfood.service.ReportService.Report;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportServletTest {
    @Test
    void exportsUtf8RowsWithFilterAndEscapesUntrustedLabels() {
        var from = LocalDate.of(2030, 5, 1);
        var report = new Report(3, 2, BigDecimal.TEN, BigDecimal.TEN, List.of(),
                List.of(new Row("2030-05", 1, BigDecimal.TEN)),
                List.of(new Row("Gà, \"giòn\"\nĐặc biệt", 1, BigDecimal.TEN)),
                List.of(new Row("  =1+1", 1, BigDecimal.TEN), new Row("\tMón", 1, BigDecimal.TEN)));
        var output = new StringWriter();
        ReportServlet.writeCsv(new PrintWriter(output), new Filter(from, from.plusDays(1), Group.MONTH), report);
        var csv = output.toString();
        assertTrue(csv.startsWith("\uFEFF\"Phần\",\"Chỉ số / Nhãn\",\"Số lượng\",\"Số tiền (VND)\"\r\n"));
        assertTrue(csv.contains("Từ ngày 2030-05-01"));
        assertTrue(csv.contains("Đến ngày 2030-05-02"));
        assertTrue(csv.contains("Nhóm theo Tháng"));
        assertTrue(csv.contains("\"2030-05\",1,10\r\n"));
        assertTrue(csv.contains("\"Gà, \"\"giòn\"\"\nĐặc biệt\",1,10\r\n"));
        assertTrue(csv.contains("\"'  =1+1\",1,10\r\n"));
        assertTrue(csv.contains("\"'\tMón\",1,10\r\n"));
        assertFalse(csv.contains("\"  =1+1\""));
    }
}
