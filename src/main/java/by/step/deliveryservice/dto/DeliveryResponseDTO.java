package by.step.deliveryservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DeliveryResponseDTO {
    private Long id;
    private Long orderId;
    private Long driverId;
    private String driverName;
    private String driverPhone;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Double durationHours;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}