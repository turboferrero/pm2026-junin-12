package ar.edu.unnoba.pm2026.courses.dto;

import java.math.BigDecimal;

public record CourseRevenueReportResponseDTO(
        Long courseId,
        String courseTitle,
        int enrolledCount,
        BigDecimal totalRevenue
) {
}