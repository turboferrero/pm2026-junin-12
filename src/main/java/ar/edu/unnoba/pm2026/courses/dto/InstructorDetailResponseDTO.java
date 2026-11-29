package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Instructor;
import java.util.List;

public record InstructorDetailResponseDTO(
        Long id,
        String name,
        String lastName,
        String email,
        List<String> specialties,
        List<CourseSummaryDTO> courses
) {
    public static InstructorDetailResponseDTO from(Instructor instructor) {
        return new InstructorDetailResponseDTO(
                instructor.getId(),
                instructor.getNombre(),
                instructor.getApellido(),
                instructor.getEmail(),
                instructor.getEspecialidadesNombres(),
                instructor.getCursosResumen()
        );
    }
}