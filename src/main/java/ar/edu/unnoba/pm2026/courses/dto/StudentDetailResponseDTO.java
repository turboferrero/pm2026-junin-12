package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Enrollment;
import ar.edu.unnoba.pm2026.courses.model.Student;

import java.util.ArrayList;
import java.util.List;

public record StudentDetailResponseDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        String dni,
        int enrolledCoursesCount,
        List<String> enrolledCourseTitles
) {
    public static StudentDetailResponseDTO from(Student student) {
        List<String> courseTitles = new ArrayList<>();
        if (student.getInscripciones() != null) {
            for (Enrollment enrollment : student.getInscripciones()) {
                if (enrollment.getCurso() != null) {
                    courseTitles.add(enrollment.getCurso().getTitulo());
                }
            }
        }
        return new StudentDetailResponseDTO(
                student.getId(),
                student.getNombre(),
                student.getApellido(),
                student.getEmail(),
                student.getDni(),
                courseTitles.size(),
                courseTitles
        );
    }
}