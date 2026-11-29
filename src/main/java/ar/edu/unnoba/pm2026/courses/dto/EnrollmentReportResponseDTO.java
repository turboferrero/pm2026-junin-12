package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Enrollment;

import java.math.BigDecimal;
import java.util.Date;

public record EnrollmentReportResponseDTO(
        Long enrollmentId,
        Date enrollmentDate,
        Long courseId,
        String courseTitle,
        Long studentId,
        String studentName,
        BigDecimal basePrice,
        BigDecimal finalPrice
) {
    public static EnrollmentReportResponseDTO from(Enrollment enrollment) {
        String fullName = enrollment.getEstudiante().getNombre() + " " + enrollment.getEstudiante().getApellido();
        return new EnrollmentReportResponseDTO(
                enrollment.getId(),
                enrollment.getFechaInscripcion(),
                enrollment.getCurso().getId(),
                enrollment.getCurso().getTitulo(),
                enrollment.getEstudiante().getId(),
                fullName,
                enrollment.getCurso().getPrecioBase(),
                enrollment.getPrecioFinal()
        );
    }
}