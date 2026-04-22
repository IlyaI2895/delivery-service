package by.step.deliveryservice.mapper;

import by.step.deliveryservice.dto.CreateDriverRequestDTO;
import by.step.deliveryservice.dto.DriverResponseDTO;
import by.step.deliveryservice.dto.UpdateDriverStatusDTO;
import by.step.deliveryservice.entity.Driver;
import org.mapstruct.*;
import java.time.LocalDateTime;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        imports = {LocalDateTime.class}, uses    = {DeliveryMappingHelper.class})
public interface DriverMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "свободен")
    @Mapping(target = "createdAt", expression = "java(LocalDateTime.now())")
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deliveries", ignore = true)
    Driver toEntity(CreateDriverRequestDTO dto);

    @Mapping(target = "fullName", expression = "java(driver.getFirstName() + \" \" + driver.getLastName())")
    @Mapping(target = "deliveryCount", ignore = true)
    DriverResponseDTO toResponseDTO(Driver driver);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", expression = "java(LocalDateTime.now())")
    @Mapping(target = "deliveries", ignore = true)
    void updateDriverStatus(@MappingTarget Driver driver, UpdateDriverStatusDTO dto);

    @AfterMapping
    default void afterMapping(@MappingTarget Driver driver) {
        if (driver.getStatus() == null) {
            driver.setStatus("свободен");
        }
    }
}