package by.step.deliveryservice.dto;

import lombok.Data;

@Data
public class UpdateOrderStatusRequest {
    private String status;
    private Long managerId;
    private String comment;
}