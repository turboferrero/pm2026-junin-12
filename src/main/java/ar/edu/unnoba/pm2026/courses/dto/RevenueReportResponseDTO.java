package ar.edu.unnoba.pm2026.courses.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RevenueReportResponseDTO(
        LocalDate fromDate,
        LocalDate toDate,
        BigDecimal totalRevenue
) {
}