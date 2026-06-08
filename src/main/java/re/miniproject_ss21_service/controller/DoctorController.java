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
@RequestMapping("/api/doctor")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
public class DoctorController {

    // View own schedule (example)
    @GetMapping("/appointments")
    public ResponseEntity<?> viewOwnSchedule() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username = userDetails.getUsername();
        // In a real implementation you would query appointments by the doctor linked to this user
        return ResponseEntity.ok(new MessageResponse("Returning schedule for doctor: " + username));
    }

    // Create prescription (example)
    @PostMapping("/prescriptions")
    public ResponseEntity<?> createPrescription(@RequestBody Map<String, Object> payload) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username = userDetails.getUsername();
        // Real implementation would persist a Prescription entity with details from payload
        return ResponseEntity.ok(new MessageResponse("Prescription created by doctor: " + username));
    }
}
