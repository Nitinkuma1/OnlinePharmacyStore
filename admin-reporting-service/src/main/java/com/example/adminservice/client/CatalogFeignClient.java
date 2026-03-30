package com.example.adminservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.time.LocalDate;

@FeignClient(name = "catalog-prescription-service")
public interface CatalogFeignClient {

    // @PostMapping is used for HTTP POST requests.
    @PostMapping("/api/admin/medicines")
    Object createMedicine(@RequestHeader("Authorization") String authorization,
            // @RequestBody maps the JSON body to the request object.
            @RequestBody CreateMedicineRequest request);

    record CreateMedicineRequest(
            String name,
            String category,
            double price,
            int stock,
            boolean requiresPrescription,
            LocalDate expiryDate) {
    }
}
