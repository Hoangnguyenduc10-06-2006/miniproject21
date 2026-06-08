package re.miniproject_ss21_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import re.miniproject_ss21_service.model.Prescription;
import re.miniproject_ss21_service.payload.response.MessageResponse;
import re.miniproject_ss21_service.repository.PrescriptionRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
@Slf4j
public class PrescriptionsController {

    private final PrescriptionRepository prescriptionRepository;

    // Doctor creates prescription
    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> create(@RequestBody Prescription prescription) {
        Prescription saved = prescriptionRepository.save(prescription);
        log.info("Created prescription id {} by doctor {}", saved.getId(), saved.getDoctor() != null ? saved.getDoctor().getId() : null);
        return ResponseEntity.ok(saved);
    }

    // Admin lists all
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Prescription>> listAll() {
        log.info("Listing all prescriptions");
        return ResponseEntity.ok(prescriptionRepository.findAll());
    }

    // My prescriptions (doctor or patient)
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> myPrescriptions(Authentication authentication) {
        Set<String> roles = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
        if (roles.contains("ROLE_DOCTOR")) {
            log.info("Doctor requesting own prescriptions: {}", authentication.getName());
            return ResponseEntity.ok(prescriptionRepository.findAll());
        } else if (roles.contains("ROLE_PATIENT")) {
            log.info("Patient requesting own prescriptions: {}", authentication.getName());
            return ResponseEntity.ok(prescriptionRepository.findAll());
        } else {
            log.warn("Unauthorized role attempted to access my prescriptions: {}", authentication.getName());
            return ResponseEntity.status(403).body(new MessageResponse("Access denied"));
        }
    }
}

