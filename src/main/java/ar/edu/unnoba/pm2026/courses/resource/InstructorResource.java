package ar.edu.unnoba.pm2026.courses.resource;

import ar.edu.unnoba.pm2026.courses.dto.*;
import ar.edu.unnoba.pm2026.courses.model.Instructor;
import ar.edu.unnoba.pm2026.courses.service.AuthenticathionService;
import ar.edu.unnoba.pm2026.courses.service.AuthorizationService;
import ar.edu.unnoba.pm2026.courses.service.CourseService;
import ar.edu.unnoba.pm2026.courses.service.InstructorService;
import org.modelmapper.ModelMapper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/instructor")
public class InstructorResource {

    private final InstructorService instructorService;
    private final ModelMapper modelMapper;
    private final AuthenticathionService authenticathionService;
    private final AuthorizationService authorizationService;
    private final CourseService courseService;

    public InstructorResource(
            InstructorService instructorService,
            ModelMapper modelMapper,
            AuthenticathionService authenticathionService,
            AuthorizationService authorizationService,
            CourseService courseService) {
        this.instructorService = instructorService;
        this.modelMapper = modelMapper;
        this.authenticathionService = authenticathionService;
        this.authorizationService = authorizationService;
        this.courseService = courseService;
    }

    @PostMapping(value = "/auth", produces = "application/json")
    public ResponseEntity<?> authentication(@RequestBody InstructorAuthenticationRequestDTO dto) {
        Instructor instructor = new Instructor();
        instructor.setEmail(dto.email());
        instructor.setContrasenia(dto.password());

        try {
            String token = authenticathionService.authenticate(instructor);
            return ResponseEntity.status(HttpStatus.OK).body(Map.of("token", token));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateInstructorRequestDTO dto) {
        Instructor instructor = new Instructor();
        instructor.setEmail(dto.email());
        instructor.setContrasenia(dto.password());
        try {
            instructorService.create(instructor);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @GetMapping(value = "/courses", produces = "application/json")
    public ResponseEntity<?> getCourses(@RequestHeader("Authorization") String token) {
        try {
            Instructor instructor = authorizationService.authorize(token);
            List<InstructorCoursesResponseDTO> courses = courseService.getCoursesByInstructorId(instructor.getId());
            return ResponseEntity.status(HttpStatus.OK).body(courses);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping(value = "/courses/{id}", produces = "application/json")
    public ResponseEntity<?> getCourse(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        Instructor instructor;
        try {
            instructor = authorizationService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            InstructorCoursesDetalleResponseDTO course = courseService.getCourseById(id, instructor.getId());
            return ResponseEntity.status(HttpStatus.OK).body(course);
        } catch (RuntimeException e) {
            if ("Curso no encontrado".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @PostMapping(value = "/courses", consumes = "application/json")
    public ResponseEntity<?> createCourse(
            @RequestBody CreateCourseRequestDTO dto,
            @RequestHeader("Authorization") String token) {

        Instructor instructor;
        try {
            instructor = authorizationService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            courseService.createCourse(dto, instructor);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/courses/{id}")
    public ResponseEntity<?> updateCourse(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token,
            @RequestBody UpdateCourseRequesDTO dto) {

        Instructor instructor;
        try {
            instructor = authorizationService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            courseService.updateCourse(id, instructor.getId(), dto);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (RuntimeException e) {
            if ("Curso no encontrado".equals(e.getMessage())) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<?> deleteCourse(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        Instructor instructor;
        try {
            instructor = authorizationService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            courseService.deleteCourse(id, instructor.getId());
            return ResponseEntity.noContent().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (RuntimeException e) {
            if ("Curso no encontrado".equals(e.getMessage())) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @PostMapping("/courses/{id}/approval-requests")
    public ResponseEntity<?> requestApproval(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token,
            @RequestBody(required = false) ApprovalRequestDTO dto) {

        Instructor instructor;
        try {
            instructor = authorizationService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            courseService.requestApproval(id, instructor.getId(), dto);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (RuntimeException e) {
            if ("Curso no encontrado".equals(e.getMessage())) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping("/approval-requests")
    public ResponseEntity<?> getApprovalRequests(@RequestHeader("Authorization") String token) {
        try {
            Instructor instructor = authorizationService.authorize(token);
            List<ApprovalRequestResponseDTO> solicitudes = courseService.getApprovalRequestsByInstructorId(instructor.getId());
            return ResponseEntity.ok(solicitudes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @GetMapping("/courses/{id}/students")
    public ResponseEntity<?> getCourseStudents(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        Instructor instructor;
        try {
            instructor = authorizationService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            List<CourseStudentResponseDTO> students = courseService.getStudentsByCourseId(id, instructor.getId());
            return ResponseEntity.ok(students);
        } catch (RuntimeException e) {
            if ("Curso no encontrado".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping(value = "/revenue/enrollments", produces = "application/json")
    public ResponseEntity<?> getRevenueEnrollments(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestParam(name = "fromDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(name = "toDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Instructor instructor;
        try {
            instructor = authorizationService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            InstructorRevenueEnrollmentsResponseDTO response =
                    courseService.getInstructorRevenueEnrollments(
                            instructor.getId(), fromDate, toDate);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }
}