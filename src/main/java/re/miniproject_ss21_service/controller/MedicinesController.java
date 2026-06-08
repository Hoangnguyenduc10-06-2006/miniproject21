package re.miniproject_ss21_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import re.miniproject_ss21_service.model.Medicine;
import re.miniproject_ss21_service.payload.response.MessageResponse;
import re.miniproject_ss21_service.repository.MedicineRepository;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class MedicinesController {

    private final MedicineRepository medicineRepository;

    @GetMapping
    public ResponseEntity<List<Medicine>> list() {
        log.info("Listing medicines");
        return ResponseEntity.ok(medicineRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return medicineRepository.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Medicine> create(@RequestBody Medicine medicine) {
        Medicine saved = medicineRepository.save(medicine);
        log.info("Created medicine {}", saved.getName());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Medicine update) {
        return medicineRepository.findById(id).map(m -> {
            m.setName(update.getName());
            m.setUnit(update.getUnit());
            m.setQuantity(update.getQuantity());
            m.setDescription(update.getDescription());
            medicineRepository.save(m);
            log.info("Updated medicine id {}", id);
            return ResponseEntity.ok(m);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!medicineRepository.existsById(id)) return ResponseEntity.notFound().build();
        medicineRepository.deleteById(id);
        log.info("Deleted medicine id {}", id);
        return ResponseEntity.ok(new MessageResponse("Medicine deleted"));
    }
}

