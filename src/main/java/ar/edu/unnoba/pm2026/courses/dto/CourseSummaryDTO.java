package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Course;
import java.util.Date;

public record CourseSummaryDTO(
        Long id,
        String title,
        String state,
        Date startDate,
        int enrolledCount
) {
    public static CourseSummaryDTO from(Course course) {
        return new CourseSummaryDTO(
                course.getId(),
                course.getTitulo(),
                course.getEstadoNombre(),
                course.getFechaInicio(),
                course.getCantidadInscriptos()
        );
    }
}
