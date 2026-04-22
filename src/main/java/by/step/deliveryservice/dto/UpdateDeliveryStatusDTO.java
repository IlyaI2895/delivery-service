package by.step.deliveryservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class UpdateDeliveryStatusDTO {
    @NotNull(message = "Delivery ID is required")
    @Positive(message = "Delivery ID must be positive")
    private Long deliveryId;

    @NotNull(message = "New status is required")
    private String newStatus;
    private String status;

    private String notes;
}
