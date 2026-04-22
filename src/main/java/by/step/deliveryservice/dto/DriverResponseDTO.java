package by.step.deliveryservice.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DriverResponseDTO {
    private Long id;
    private String firstName;
        private String lastName;
        private String fullName;
        private String phone;
        private String email;
        private String licenseNumber;
        private LocalDate hireDate;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Long deliveryCount;
    }

