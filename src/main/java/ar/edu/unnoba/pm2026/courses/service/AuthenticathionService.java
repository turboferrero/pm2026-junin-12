package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.model.Administrator;
import ar.edu.unnoba.pm2026.courses.model.Instructor;

public interface AuthenticathionService {
    String authenticate(Instructor instructor) throws Exception;
    String authenticateAdmin(Administrator administrator) throws Exception;
}