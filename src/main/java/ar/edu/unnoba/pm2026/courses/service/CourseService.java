package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.*;
import ar.edu.unnoba.pm2026.courses.model.Instructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface CourseService {

    List<InstructorCoursesResponseDTO> getCoursesByInstructorId(Long instructorId);
    List<CourseResponseDTO> getApprovedCourses();
    List<EnrolledStudentResponseDTO> getEnrolledStudents(Long courseId);
    CourseDetailResponseDTO getCourseDetail(Long id);
    InstructorCoursesDetalleResponseDTO getCourseById(Long courseId, Long instructorId);
    void createCourse(CreateCourseRequestDTO dto, Instructor instructor);
    void updateCourse(Long courseId, Long instructorId, UpdateCourseRequesDTO dto);
    void deleteCourse(Long courseId, Long instructorId);
    void requestApproval(Long courseId, Long instructorId, ApprovalRequestDTO dto);
    List<ApprovalRequestResponseDTO> getApprovalRequestsByInstructorId(Long instructorId);
    List<CourseStudentResponseDTO> getStudentsByCourseId(Long courseId, Long instructorId);
    BigDecimal getInstructorRevenue(Long instructorId);
    InstructorRevenueEnrollmentsResponseDTO getInstructorRevenueEnrollments(Long instructorId, LocalDate fromDate, LocalDate toDate);
    public RevenueReportResponseDTO getGlobalRevenueReport(LocalDate fromDate, LocalDate toDate);
    public List<CourseRevenueReportResponseDTO> getCoursesRevenueReport(LocalDate fromDate, LocalDate toDate);
    public List<EnrollmentReportResponseDTO> getEnrollmentsReport(LocalDate fromDate, LocalDate toDate);
}