package com.example.catalogservice.service;

import com.example.catalogservice.entity.Medicine;
import com.example.catalogservice.repo.MedicineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

// @Service marks this class as a Service component containing business logic.
@Service
public class MedicineService {

	private static final Logger log = LoggerFactory.getLogger(MedicineService.class);

	private final MedicineRepository medicineRepository;

	public MedicineService(MedicineRepository medicineRepository) {
		this.medicineRepository = medicineRepository;
	}

	public List<Medicine> listMedicines(String search, String category, String sort) {
		try {
			List<Medicine> meds;

			if (search != null && category != null) {
				meds = medicineRepository.findByNameContainingIgnoreCase(search).stream()
						.filter(m -> m.getCategory() != null && m.getCategory().equalsIgnoreCase(category))
						.toList();
			} else if (search != null) {
				meds = medicineRepository.findByNameContainingIgnoreCase(search);
			} else if (category != null) {
				meds = medicineRepository.findByCategoryContainingIgnoreCase(category);
			} else {
				meds = medicineRepository.findAll();
			}

			if ("price".equalsIgnoreCase(sort)) {
				meds = meds.stream().sorted(Comparator.comparingDouble(Medicine::getPrice)).toList();
			} else {
				meds = meds.stream().sorted(Comparator.comparing(Medicine::getName, String.CASE_INSENSITIVE_ORDER)).toList();
			}

			log.info("Listed {} medicines (search={}, category={}, sort={})", meds.size(), search, category, sort);
			return meds;
		} catch (Exception e) {
			log.error("Error listing medicines (search={}, category={}, sort={})", search, category, sort, e);
			throw new RuntimeException("Failed to list medicines", e);
		}
	}

	public Medicine getMedicineById(Long id) {
		try {
			Medicine medicine = medicineRepository.findById(id)
					.orElseThrow(() -> new IllegalArgumentException("Medicine not found"));
			log.info("Fetched medicine: {} (id: {})", medicine.getName(), id);
			return medicine;
		} catch (IllegalArgumentException e) {
			log.warn("Medicine not found: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("Error fetching medicine with id: {}", id, e);
			throw new RuntimeException("Failed to fetch medicine", e);
		}
	}
}
