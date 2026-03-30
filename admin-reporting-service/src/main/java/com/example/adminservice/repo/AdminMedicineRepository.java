package com.example.adminservice.repo;

import com.example.adminservice.domain.AdminMedicine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminMedicineRepository extends JpaRepository<AdminMedicine, Long> {
}

