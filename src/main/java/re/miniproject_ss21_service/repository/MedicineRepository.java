package re.miniproject_ss21_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import re.miniproject_ss21_service.model.Medicine;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
}

