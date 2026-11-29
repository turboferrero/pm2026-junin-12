package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.CourseResponseDTO;
import ar.edu.unnoba.pm2026.courses.dto.InstructorDetailResponseDTO;
import ar.edu.unnoba.pm2026.courses.dto.InstructorResponseDTO;
import ar.edu.unnoba.pm2026.courses.model.Instructor;
import java.util.List;

public interface InstructorService {
    public void create(Instructor instructor) throws Exception;
    public Instructor findByEmail(String email);
    public List<InstructorResponseDTO> getAllInstructors();
    public InstructorDetailResponseDTO getInstructorDetail(Long id);
    public List<CourseResponseDTO> getPublishedCoursesByInstructor(Long instructorId);
    public List<CourseResponseDTO> getPendingCoursesByInstructor(Long instructorId);
}
