package re.miniproject_ss21_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import re.miniproject_ss21_service.payload.response.MessageResponse;
import re.miniproject_ss21_service.security.UserDetailsImpl;

import java.util.Map;

@RestController
@RequestMapping("/api/patient")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATIENT')")
public class PatientController {

    // Book an appointment (example)
    @PostMapping("/appointments")
    public ResponseEntity<?> bookAppointment(@RequestBody Map<String, Object> payload) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username = userDetails.getUsername();
        // Real implementation would validate payload and persist an Appointment entity
        return ResponseEntity.ok(new MessageResponse("Appointment requested by patient: " + username));
    }

    // View own profile (example)
    @GetMapping("/profile")
    public ResponseEntity<?> viewProfile() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(userDetails);
    }

    // View prescriptions (example)
    @GetMapping("/prescriptions")
    public ResponseEntity<?> viewPrescriptions() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // Real implementation would query prescriptions for this patient
        return ResponseEntity.ok(new MessageResponse("Returning prescriptions for patient: " + userDetails.getUsername()));
    }
}

