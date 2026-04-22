package by.step.deliveryservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AssignDeliveryRequestDTO {
    @NotNull(message = "Order ID is required")
    @Positive(message = "Order ID must be positive")
    private Long orderId;

    @NotNull(message = "Driver ID is required")
    @Positive(message = "Driver ID must be positive")
    private Long driverId;

    private String notes;
}