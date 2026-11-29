package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Student;

public record StudentResponseDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        String dni
) {
    public static StudentResponseDTO from(Student student) {
        return new StudentResponseDTO(
                student.getId(),
                student.getNombre(),
                student.getApellido(),
                student.getEmail(),
                student.getDni()
        );
    }
}
