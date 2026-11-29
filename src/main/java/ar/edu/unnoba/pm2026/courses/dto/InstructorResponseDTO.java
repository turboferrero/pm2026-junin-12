package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Instructor;
import java.util.List;

public record InstructorResponseDTO(
        Long id,
        String name,
        String lastName,
        String email,
        List<String> specialties
) {
    public static InstructorResponseDTO from(Instructor instructor) {
        return new InstructorResponseDTO(
                instructor.getId(),
                instructor.getNombre(),
                instructor.getApellido(),
                instructor.getEmail(),
                instructor.getEspecialidadesNombres()
        );
    }
}