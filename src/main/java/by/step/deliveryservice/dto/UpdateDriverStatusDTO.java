package by.step.deliveryservice.dto;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Data
public class UpdateDriverStatusDTO {
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "в дороге|свободен|не активен",
            message = "Status must be: в дороге, свободен, or не активен")
    private String status;
    }

