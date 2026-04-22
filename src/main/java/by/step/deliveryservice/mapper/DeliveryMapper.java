package by.step.deliveryservice.mapper;


import by.step.deliveryservice.dto.AssignDeliveryRequestDTO;
import by.step.deliveryservice.dto.DeliveryResponseDTO;
import by.step.deliveryservice.entity.Delivery;
import org.mapstruct.*;
import java.time.Duration;
import java.time.LocalDateTime;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        imports = {LocalDateTime.class})
public interface DeliveryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "assigned")
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "createdAt", expression = "java(LocalDateTime.now())")
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "driver", ignore = true)
    Delivery toEntity(AssignDeliveryRequestDTO dto);

    @Mapping(target = "driverName", source = "delivery", qualifiedByName = "getDriverName")
    @Mapping(target = "driverPhone", source = "delivery", qualifiedByName = "getDriverPhone")
    @Mapping(target = "durationHours", source = "delivery", qualifiedByName = "calculateDuration")
    DeliveryResponseDTO toResponseDTO(Delivery delivery);

    @AfterMapping
    default void afterMapping(@MappingTarget Delivery delivery) {
        if (delivery.getNotes() == null) {
            delivery.setNotes("");
        }
    }

    @Named("getDriverName")
    default String getDriverName(Delivery delivery) {
        if (delivery == null || delivery.getDriver() == null) {
            return null;
        }
        return delivery.getDriver().getFirstName() + " " + delivery.getDriver().getLastName();
    }

    @Named("getDriverPhone")
    default String getDriverPhone(Delivery delivery) {
        if (delivery == null || delivery.getDriver() == null) {
            return null;
        }
        return delivery.getDriver().getPhone();
    }

    @Named("calculateDuration")
    default Double calculateDuration(Delivery delivery) {
        if (delivery == null || delivery.getStartedAt() == null || delivery.getCompletedAt() == null) {
            return null;
        }
        return Duration.between(delivery.getStartedAt(), delivery.getCompletedAt()).toMinutes() / 60.0;
    }
}