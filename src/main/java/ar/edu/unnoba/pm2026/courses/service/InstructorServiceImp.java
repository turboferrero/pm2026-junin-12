package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.CourseResponseDTO;
import ar.edu.unnoba.pm2026.courses.dto.InstructorDetailResponseDTO;
import ar.edu.unnoba.pm2026.courses.dto.InstructorResponseDTO;
import ar.edu.unnoba.pm2026.courses.model.Course;
import ar.edu.unnoba.pm2026.courses.model.Instructor;
import ar.edu.unnoba.pm2026.courses.model.PendingApproval;
import ar.edu.unnoba.pm2026.courses.repository.CourseRepository;
import ar.edu.unnoba.pm2026.courses.repository.InstructorRepository;
import ar.edu.unnoba.pm2026.courses.util.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class InstructorServiceImp implements InstructorService {
    private final InstructorRepository instructorRepository;
    private final PasswordEncoder passwordEncoder;
    private final CourseRepository courseRepository;

    public InstructorServiceImp(InstructorRepository instructorRepository, PasswordEncoder passwordEncoder,  CourseRepository courseRepository) {
        this.instructorRepository = instructorRepository;
        this.passwordEncoder = passwordEncoder;
         this.courseRepository = courseRepository;
    }
    @Override
    public void create(Instructor instructor) throws Exception {
        Instructor existente=findByEmail(instructor.getEmail());
        if(existente!=null){
            throw new Exception("El email ya existe en el sistema");
        }
        instructor.setContrasenia(passwordEncoder.encode(instructor.getContrasenia()));
        instructorRepository.save(instructor);
    }

    @Override
    public Instructor findByEmail(String email) {
        return instructorRepository.findByEmail(email);
    }

    @Override
    public List<InstructorResponseDTO> getAllInstructors() {
        List<Instructor> instructors = instructorRepository.findAll();
        List<InstructorResponseDTO> response = new ArrayList<>();

        for (Instructor instructor : instructors) {
            response.add(InstructorResponseDTO.from(instructor));
        }

        return response;
    }

    @Override
    public InstructorDetailResponseDTO getInstructorDetail(Long id) {
        Instructor instructor = instructorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No existe un instructor con el ID proporcionado"));

        return InstructorDetailResponseDTO.from(instructor);
    }

    @Override
    public List<CourseResponseDTO> getPublishedCoursesByInstructor(Long instructorId) {
        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new NoSuchElementException("No existe un instructor con el ID proporcionado"));

        List<CourseResponseDTO> response = new ArrayList<>();
        for (Course course : instructor.getPublishedCourses()) {
            response.add(CourseResponseDTO.from(course));
        }

        return response;
    }

    @Override
    public List<CourseResponseDTO> getPendingCoursesByInstructor(Long instructorId) {
        if (!instructorRepository.existsById(instructorId)) {
            throw new NoSuchElementException("Instructor no encontrado");
        }

        List<Course> courses = courseRepository.findByCreadorIdAndCourseState(instructorId, new PendingApproval());
        List<CourseResponseDTO> response = new ArrayList<>();
        for (Course course : courses) {
            response.add(CourseResponseDTO.from(course));
        }
        return response;
    }
}
