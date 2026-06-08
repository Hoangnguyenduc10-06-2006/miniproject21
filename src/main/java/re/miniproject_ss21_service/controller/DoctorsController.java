package re.miniproject_ss21_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import re.miniproject_ss21_service.model.Doctor;
import re.miniproject_ss21_service.payload.response.MessageResponse;
import re.miniproject_ss21_service.repository.DoctorRepository;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class DoctorsController {

    private final DoctorRepository doctorRepository;

    @GetMapping
    public ResponseEntity<List<Doctor>> list() {
        log.info("Listing doctors");
        return ResponseEntity.ok(doctorRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return doctorRepository.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Doctor> create(@RequestBody Doctor doctor) {
        Doctor saved = doctorRepository.save(doctor);
        log.info("Created doctor {}", saved.getEmail());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Doctor update) {
        return doctorRepository.findById(id).map(d -> {
            d.setFullName(update.getFullName());
            d.setEmail(update.getEmail());
            d.setPhone(update.getPhone());
            d.setSpecialty(update.getSpecialty());
            doctorRepository.save(d);
            log.info("Updated doctor id {}", id);
            return ResponseEntity.ok(d);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!doctorRepository.existsById(id)) return ResponseEntity.notFound().build();
        doctorRepository.deleteById(id);
        log.info("Deleted doctor id {}", id);
        return ResponseEntity.ok(new MessageResponse("Doctor deleted"));
    }
}

