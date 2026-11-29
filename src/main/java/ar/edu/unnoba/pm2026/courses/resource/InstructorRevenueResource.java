package ar.edu.unnoba.pm2026.courses.resource;

import ar.edu.unnoba.pm2026.courses.model.Instructor;
import ar.edu.unnoba.pm2026.courses.service.AuthorizationService;
import ar.edu.unnoba.pm2026.courses.service.CourseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/instructors")
public class InstructorRevenueResource {

    private final AuthorizationService authorizationService;
    private final CourseService courseService;

    public InstructorRevenueResource(
            AuthorizationService authorizationService,
            CourseService courseService) {
        this.authorizationService = authorizationService;
        this.courseService = courseService;
    }

    @GetMapping("/me/revenue")
    public ResponseEntity<?> getRevenue(
            @RequestHeader("Authorization") String token) {

        Instructor instructor;

        try {
            instructor = authorizationService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).build();
        }

        try {
            BigDecimal revenue =
                    courseService.getInstructorRevenue(instructor.getId());

            return ResponseEntity.ok(revenue);

        } catch (Exception e) {
            return ResponseEntity.status(403).build();
        }
    }
}