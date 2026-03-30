package com.example.catalogservice.repo;

import com.example.catalogservice.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// @Repository marks this interface as a Data Access Object (DAO).
@org.springframework.stereotype.Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
	List<Medicine> findByNameContainingIgnoreCase(String search);
	List<Medicine> findByCategoryContainingIgnoreCase(String category);
}

