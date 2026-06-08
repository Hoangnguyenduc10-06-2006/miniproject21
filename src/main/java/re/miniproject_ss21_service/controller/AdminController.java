package re.miniproject_ss21_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import re.miniproject_ss21_service.model.Doctor;
import re.miniproject_ss21_service.model.Medicine;
import re.miniproject_ss21_service.model.User;
import re.miniproject_ss21_service.payload.response.MessageResponse;
import re.miniproject_ss21_service.repository.DoctorRepository;
import re.miniproject_ss21_service.repository.MedicineRepository;
import re.miniproject_ss21_service.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final MedicineRepository medicineRepository;

    // User CRUD (basic examples)
    @GetMapping("/users")
    public ResponseEntity<List<User>> listUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) return ResponseEntity.notFound().build();
        userRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("User deleted"));
    }

    @PutMapping("/users/{id}/lock")
    public ResponseEntity<?> lockOrUnlockUser(@PathVariable Long id, @RequestParam boolean lock) {
        return userRepository.findById(id).map(user -> {
            user.setEnabled(!lock);
            userRepository.save(user);
            return ResponseEntity.ok(new MessageResponse(lock ? "User locked" : "User unlocked"));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Doctor CRUD (example)
    @PostMapping("/doctors")
    public ResponseEntity<Doctor> createDoctor(@RequestBody Doctor doctor) {
        Doctor saved = doctorRepository.save(doctor);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> listDoctors() {
        return ResponseEntity.ok(doctorRepository.findAll());
    }

    // Medicine CRUD (example)
    @PostMapping("/medicines")
    public ResponseEntity<Medicine> createMedicine(@RequestBody Medicine medicine) {
        Medicine saved = medicineRepository.save(medicine);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/medicines")
    public ResponseEntity<List<Medicine>> listMedicines() {
        return ResponseEntity.ok(medicineRepository.findAll());
    }
}

