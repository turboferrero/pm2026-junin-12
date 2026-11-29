package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.*;
import ar.edu.unnoba.pm2026.courses.model.Student;

import java.util.List;

public interface StudentService {
    void register(CreateStudentRequestDTO dto);
    String authenticate(StudentAuthenticationRequestDTO dto);
    Student authorize(String authorizationHeader);
    List<StudentCourseResponseDTO> getAvailableCourses(Student student);
    StudentCourseResponseDTO getCourseDetail(Student student, long courseId);
    EnrollmentResponseDTO enroll(Student student, CreateEnrollmentRequestDTO dto);
    List<EnrollmentResponseDTO> getMyEnrollments(Student student);
    public List<StudentResponseDTO> getAllStudents();
    public StudentDetailResponseDTO getStudentDetail(Long id);
    public List<CourseResponseDTO> getEnrolledCoursesByStudent(Long studentId);
}
