package re.miniproject_ss21_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import re.miniproject_ss21_service.model.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
}

