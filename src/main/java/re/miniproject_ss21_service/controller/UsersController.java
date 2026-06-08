package re.miniproject_ss21_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import re.miniproject_ss21_service.model.User;
import re.miniproject_ss21_service.payload.response.MessageResponse;
import re.miniproject_ss21_service.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class UsersController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public ResponseEntity<List<User>> listUsers() {
        log.info("Listing all users");
        return ResponseEntity.ok(userRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        return userRepository.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        if (userRepository.existsByUsername(user.getUsername())) return ResponseEntity.badRequest().body(new MessageResponse("Username exists"));
        if (userRepository.existsByEmail(user.getEmail())) return ResponseEntity.badRequest().body(new MessageResponse("Email exists"));
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User saved = userRepository.save(user);
        log.info("Created user {}", saved.getUsername());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User update) {
        return userRepository.findById(id).map(user -> {
            user.setEmail(update.getEmail());
            user.setUsername(update.getUsername());
            if (update.getPassword() != null && !update.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(update.getPassword()));
            }
            userRepository.save(user);
            log.info("Updated user {}", user.getUsername());
            return ResponseEntity.ok(user);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) return ResponseEntity.notFound().build();
        userRepository.deleteById(id);
        log.info("Deleted user with id {}", id);
        return ResponseEntity.ok(new MessageResponse("User deleted"));
    }
}

