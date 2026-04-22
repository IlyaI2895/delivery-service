package by.step.deliveryservice.mapper;

import by.step.deliveryservice.entity.Delivery;
import by.step.deliveryservice.entity.Driver;
import by.step.deliveryservice.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;
import java.time.Duration;


@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryMappingHelper {

    private final DriverRepository driverRepository;

    @Named("getDriverName")
    public String getDriverName(Delivery delivery) {
        if (delivery == null || delivery.getDriverId() == null) return null;
        try {
            return driverRepository.findById(delivery.getDriverId())
                    .map(d -> d.getFirstName() + " " + d.getLastName())
                    .orElse(null);
        } catch (Exception e) {
            log.error("Error getting driver name for delivery {}: {}", delivery.getId(), e.getMessage());
            return null;
        }
    }

    @Named("getDriverPhone")
    public String getDriverPhone(Delivery delivery) {
        if (delivery == null || delivery.getDriverId() == null) return null;
        try {
            return driverRepository.findById(delivery.getDriverId())
                    .map(Driver::getPhone)
                    .orElse(null);
        } catch (Exception e) {
            log.error("Error getting driver phone for delivery {}: {}", delivery.getId(), e.getMessage());
            return null;
        }
    }

    @Named("calculateDuration")
    public Double calculateDuration(Delivery delivery) {
        if (delivery == null || delivery.getStartedAt() == null || delivery.getCompletedAt() == null) {
            return null;
        }
        try {
            Duration duration = Duration.between(delivery.getStartedAt(), delivery.getCompletedAt());
            return duration.toMinutes() / 60.0;
        } catch (Exception e) {
            log.error("Error calculating duration for delivery {}: {}", delivery.getId(), e.getMessage());
            return null;
        }
    }
}