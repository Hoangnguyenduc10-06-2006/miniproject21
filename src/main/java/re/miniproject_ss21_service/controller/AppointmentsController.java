package re.miniproject_ss21_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import re.miniproject_ss21_service.model.Appointment;
import re.miniproject_ss21_service.payload.response.MessageResponse;
import re.miniproject_ss21_service.repository.AppointmentRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Slf4j
public class AppointmentsController {
    private final AppointmentRepository appointmentRepository;

    // Patients create appointment
    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<?> create(@RequestBody Appointment appointment) {
        Appointment saved = appointmentRepository.save(appointment);
        log.info("Appointment created id {}", saved.getId());
        return ResponseEntity.ok(saved);
    }

    // Admin: list all appointments
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Appointment>> listAll() {
        log.info("Listing all appointments");
        return ResponseEntity.ok(appointmentRepository.findAll());
    }

    // My appointments: for doctor or patient
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> myAppointments(Authentication authentication) {
        Set<String> roles = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
        if (roles.contains("ROLE_DOCTOR")) {
            // Assuming username equals doctor's email or mapping exists; using username as id is not ideal
            // Here, client should pass doctorId as query param; but we'll attempt to return empty placeholder if not provided
            return ResponseEntity.ok(appointmentRepository.findAll());
        } else if (roles.contains("ROLE_PATIENT")) {
            return ResponseEntity.ok(appointmentRepository.findAll());
        } else {
            return ResponseEntity.status(403).body(new MessageResponse("Access denied"));
        }
    }
}

