package com.fastfood.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportServiceTest {
    @Test
    void defaultsToThirtyDaysAndRejectsInvalidFilters() {
        var today = LocalDate.of(2030, 5, 2);
        assertEquals(new ReportService.Filter(today.minusDays(29), today, ReportService.Group.DAY),
                ReportService.Filter.parse(null, null, null, today));
        assertEquals(new ReportService.Filter(today, today, ReportService.Group.MONTH),
                ReportService.Filter.parse("2030-05-02", "2030-05-02", "MONTH", today));
        assertThrows(IllegalArgumentException.class,
                () -> ReportService.Filter.parse("2030-05-02", null, "DAY", today));
        assertThrows(IllegalArgumentException.class,
                () -> ReportService.Filter.parse("2030-02-30", "2030-03-01", "DAY", today));
        assertThrows(IllegalArgumentException.class,
                () -> ReportService.Filter.parse("2030-05-03", "2030-05-02", "DAY", today));
        assertThrows(IllegalArgumentException.class,
                () -> ReportService.Filter.parse(null, null, "WEEK", today));
    }
}
