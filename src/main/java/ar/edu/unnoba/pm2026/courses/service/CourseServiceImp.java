package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.*;
import ar.edu.unnoba.pm2026.courses.model.*;
import ar.edu.unnoba.pm2026.courses.repository.CourseRepository;
import ar.edu.unnoba.pm2026.courses.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Array;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
public class CourseServiceImp implements CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseServiceImp(CourseRepository courseRepository, EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public List<InstructorCoursesResponseDTO> getCoursesByInstructorId(Long instructorId) {
        List<Course> courses = courseRepository.findByCreadorId(instructorId);
        List<InstructorCoursesResponseDTO> response = new ArrayList<>();
        for (Course course : courses) {
            response.add(new InstructorCoursesResponseDTO(course.getId(), course.getTitulo(), course.getDescripcion()));
        }
        return response;
    }

    @Override
    public List<CourseResponseDTO> getApprovedCourses() {
        List<CourseResponseDTO> response = new ArrayList<>();
        List<Course> courses = courseRepository.findByCourseStateOrderByFechaInicioDesc(new Published());
        for (Course course : courses) {
            response.add(CourseResponseDTO.from(course));
        }
        return response;
    }

    @Override
    public List<EnrolledStudentResponseDTO> getEnrolledStudents(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new NoSuchElementException("No existe un curso con el ID proporcionado");
        }
        List<Enrollment> inscripciones = enrollmentRepository.findByCourseId(courseId);
        List<EnrolledStudentResponseDTO> response = new ArrayList<>();
        for (Enrollment inscripcion : inscripciones) {
            response.add(EnrolledStudentResponseDTO.from(inscripcion));
        }
        return response;
    }

    @Override
    public CourseDetailResponseDTO getCourseDetail(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No existe un curso con el ID proporcionado"));
        return CourseDetailResponseDTO.from(course);
    }

    @Override
    public InstructorCoursesDetalleResponseDTO getCourseById(Long courseId, Long instructorId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        if (course.getCreador().getId() != instructorId) {
            throw new RuntimeException("El curso no pertenece al instructor");
        }

        return new InstructorCoursesDetalleResponseDTO(
                course.getId(),
                course.getTitulo(),
                course.getDescripcion(),
                course.getFechaInicio(),
                course.getFechaCierre(),
                course.getEstadoNombre(),
                course.getCupoMaximoAlumnos(),
                course.getCantidadInscriptos(),
                course.getPrecioBase(),
                course.getEspecialidadNombre()
        );
    }

    @Override
    public void createCourse(CreateCourseRequestDTO dto, Instructor instructor) {
        Course course = new Course();
        course.setTitulo(dto.title());
        course.setDescripcion(dto.description());
        course.setFechaInicio(dto.startDate());
        course.setFechaCierre(dto.endDate());
        course.setCupoMaximoAlumnos(dto.maxCapacity());
        course.setPrecioBase(dto.basePrice());

        try {
            course.setEspecialidad(Speciality.valueOf(dto.specialty()));
        } catch (Exception e) {
            throw new IllegalArgumentException("Especialidad no válida");
        }

        course.setCreador(instructor);
        courseRepository.save(course);
    }

    @Override
    public void updateCourse(Long courseId, Long instructorId, UpdateCourseRequesDTO dto) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        if (course.getCreador().getId() != instructorId) {
            throw new RuntimeException("El curso no pertenece al instructor");
        }

        if (!course.puedeEditarseOEliminarsePorInstructor()) {
            throw new IllegalStateException("El curso no está en estado borrador");
        }

        course.setTitulo(dto.title());
        course.setDescripcion(dto.description());
        course.setFechaInicio(dto.startDate());
        course.setFechaCierre(dto.endDate());
        course.setCupoMaximoAlumnos(dto.maxCapacity());
        course.setPrecioBase(dto.basePrice());

        try {
            course.setEspecialidad(Speciality.valueOf(dto.specialty()));
        } catch (Exception e) {
            throw new IllegalArgumentException("Especialidad no válida");
        }

        courseRepository.save(course);
    }

    @Override
    public void deleteCourse(Long courseId, Long instructorId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        if (course.getCreador().getId() != instructorId) {
            throw new RuntimeException("El curso no pertenece al instructor");
        }

        if (!course.puedeEditarseOEliminarsePorInstructor()) {
            throw new IllegalStateException("El curso no está en estado borrador");
        }

        courseRepository.delete(course);
    }

    @Override
    public void requestApproval(Long courseId, Long instructorId, ApprovalRequestDTO dto) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        if (course.getCreador().getId() != instructorId) {
            throw new RuntimeException("El curso no pertenece al instructor");
        }

        ApprovalRequest solicitud = new ApprovalRequest();
        solicitud.setCurso(course);
        solicitud.setFechaSolicitud(new Date());
        solicitud.setComentarioInstructor(dto != null ? dto.instructorComment() : null);
        solicitud.setEstado(State.SUBMITTED);

        course.getSolicitudesAprobacion().add(solicitud);
        course.solicitarAprobacion();
        courseRepository.save(course);
    }

    @Override
    public List<ApprovalRequestResponseDTO> getApprovalRequestsByInstructorId(Long instructorId) {
        List<Course> courses = courseRepository.findByCreadorId(instructorId);
        List<ApprovalRequestResponseDTO> response = new ArrayList<>();

        for (Course course : courses) {
            for (ApprovalRequest solicitud : course.getSolicitudesAprobacion()) {
                response.add(ApprovalRequestResponseDTO.from(solicitud));
            }
        }
        return response;
    }

    @Override
    public List<CourseStudentResponseDTO> getStudentsByCourseId(Long courseId, Long instructorId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        if (course.getCreador().getId() != instructorId) {
            throw new RuntimeException("El curso no pertenece al instructor");
        }

        List<CourseStudentResponseDTO> students = new ArrayList<>();
        for (Enrollment enrollment : course.getInscripciones()) {
            Student student = enrollment.getEstudiante();
            students.add(new CourseStudentResponseDTO(
                    student.getId(),
                    student.getNombre(),
                    student.getApellido(),
                    student.getDni(),
                    student.getEmail(),
                    enrollment.getFechaInscripcion(),
                    enrollment.getPrecioFinal()
            ));
        }
        return students;
    }

    @Override
    public BigDecimal getInstructorRevenue(Long instructorId) {
        List<Course> courses = courseRepository.findByCreadorId(instructorId);
        BigDecimal total = BigDecimal.ZERO;

        for (Course course : courses) {
            for (Enrollment enrollment : course.getInscripciones()) {
                BigDecimal ingreso = enrollment.getPrecioFinal().multiply(new BigDecimal("0.65"));
                total = total.add(ingreso);
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
    @Override
    public InstructorRevenueEnrollmentsResponseDTO getInstructorRevenueEnrollments(
            Long instructorId, LocalDate fromDate, LocalDate toDate) {

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
        }

        List<Course> courses = courseRepository.findByCreadorId(instructorId);
        List enrollments = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Course course : courses) {
            for (Enrollment enrollment : course.getInscripciones()) {
                Date fecha = enrollment.getFechaInscripcion();
                LocalDate fechaInscripcion = fecha.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                if (fromDate != null && fechaInscripcion.isBefore(fromDate)) {
                    continue;
                }
                if (toDate != null && fechaInscripcion.isAfter(toDate)) {
                    continue;
                }

                BigDecimal monto = enrollment.getPrecioFinal()
                        .multiply(new BigDecimal("0.65"))
                        .setScale(2, RoundingMode.HALF_UP);

                Map<String, Object> detalle = new HashMap<>();
                detalle.put("enrollmentDate", fechaInscripcion);
                detalle.put("courseId", course.getId());
                detalle.put("courseTitle", course.getTitulo());
                detalle.put("amount", monto);

                enrollments.add(detalle);
                total = total.add(monto);
            }
        }

        return new InstructorRevenueEnrollmentsResponseDTO(
                total.setScale(2, RoundingMode.HALF_UP),
                enrollments
        );
    }
    @Override
    public RevenueReportResponseDTO getGlobalRevenueReport(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Rango de fechas inválido");
        }

        Date start = Date.from(fromDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(toDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusNanos(1).toInstant());

        List<Enrollment> enrollments = enrollmentRepository.findByFechaInscripcionBetween(start, end);

        BigDecimal total = BigDecimal.ZERO;
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getPrecioFinal() != null) {
                total = total.add(enrollment.getPrecioFinal());
            }
        }

        return new RevenueReportResponseDTO(fromDate, toDate, total);
    }

    @Override
    public List<CourseRevenueReportResponseDTO> getCoursesRevenueReport(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Rango de fechas inválido");
        }

        Date start = Date.from(fromDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(toDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusNanos(1).toInstant());

        List<Enrollment> enrollments = enrollmentRepository.findByFechaInscripcionBetween(start, end);

        Map<Long, List<Enrollment>> enrollmentsByCourse = new LinkedHashMap<>();
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getCurso() != null) {
                Long courseId = enrollment.getCurso().getId();
                enrollmentsByCourse.computeIfAbsent(courseId, k -> new ArrayList<>()).add(enrollment);
            }
        }

        List<CourseRevenueReportResponseDTO> report = new ArrayList<>();
        for (Map.Entry<Long, List<Enrollment>> entry : enrollmentsByCourse.entrySet()) {
            List<Enrollment> courseEnrollments = entry.getValue();
            Course course = courseEnrollments.get(0).getCurso();

            BigDecimal courseTotal = BigDecimal.ZERO;
            for (Enrollment e : courseEnrollments) {
                if (e.getPrecioFinal() != null) {
                    courseTotal = courseTotal.add(e.getPrecioFinal());
                }
            }

            report.add(new CourseRevenueReportResponseDTO(
                    course.getId(),
                    course.getTitulo(),
                    courseEnrollments.size(),
                    courseTotal
            ));
        }

        return report;
    }

    @Override
    public List<EnrollmentReportResponseDTO> getEnrollmentsReport(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Rango de fechas inválido");
        }

        Date start = Date.from(fromDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(toDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusNanos(1).toInstant());

        List<Enrollment> enrollments = enrollmentRepository.findByFechaInscripcionBetween(start, end);

        List<EnrollmentReportResponseDTO> report = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            report.add(EnrollmentReportResponseDTO.from(enrollment));
        }

        return report;
    }
}