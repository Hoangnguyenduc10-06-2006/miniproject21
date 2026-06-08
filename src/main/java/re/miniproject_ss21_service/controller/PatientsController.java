package re.miniproject_ss21_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import re.miniproject_ss21_service.model.Patient;
import re.miniproject_ss21_service.payload.response.MessageResponse;
import re.miniproject_ss21_service.repository.PatientRepository;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class PatientsController {

    private final PatientRepository patientRepository;

    @GetMapping
    public ResponseEntity<List<Patient>> list() {
        log.info("Listing patients");
        return ResponseEntity.ok(patientRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return patientRepository.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Patient> create(@RequestBody Patient patient) {
        Patient saved = patientRepository.save(patient);
        log.info("Created patient {}", saved.getFullName());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Patient update) {
        return patientRepository.findById(id).map(p -> {
            p.setFullName(update.getFullName());
            p.setAddress(update.getAddress());
            p.setBirthday(update.getBirthday());
            p.setGender(update.getGender());
            p.setPhone(update.getPhone());
            patientRepository.save(p);
            log.info("Updated patient id {}", id);
            return ResponseEntity.ok(p);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!patientRepository.existsById(id)) return ResponseEntity.notFound().build();
        patientRepository.deleteById(id);
        log.info("Deleted patient id {}", id);
        return ResponseEntity.ok(new MessageResponse("Patient deleted"));
    }
}

