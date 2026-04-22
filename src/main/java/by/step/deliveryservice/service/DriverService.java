package by.step.deliveryservice.service;


import by.step.deliveryservice.dto.CreateDriverRequestDTO;
import by.step.deliveryservice.dto.DriverResponseDTO;
import by.step.deliveryservice.dto.UpdateDriverStatusDTO;
import by.step.deliveryservice.entity.Driver;
import by.step.deliveryservice.exeption.ResourceNotFoundException;
import by.step.deliveryservice.mapper.DriverMapper;
import by.step.deliveryservice.repository.DeliveryRepository;
import by.step.deliveryservice.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final DeliveryRepository deliveryRepository;
    private final DriverMapper driverMapper;

    @Transactional
    public DriverResponseDTO createDriver(CreateDriverRequestDTO request) {
        log.info("Creating new driver: {} {}", request.getFirstName(), request.getLastName());

        // Проверяем уникальность
        if (driverRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Driver with phone " + request.getPhone() + " already exists");
        }

        if (driverRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Driver with email " + request.getEmail() + " already exists");
        }

        if (driverRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new RuntimeException("Driver with license number " + request.getLicenseNumber() + " already exists");
        }

        Driver driver = driverMapper.toEntity(request);
        Driver saved = driverRepository.save(driver);
        log.info("Driver created with id: {}", saved.getId());

        DriverResponseDTO response = driverMapper.toResponseDTO(saved);
        response.setDeliveryCount(0L);

        return response;
    }

    public DriverResponseDTO getDriver(Long id) {
        log.debug("Fetching driver with id: {}", id);
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + id));

        DriverResponseDTO response = driverMapper.toResponseDTO(driver);
        long deliveryCount = deliveryRepository.countByDriverId(driver.getId());
        response.setDeliveryCount(deliveryCount);

        return response;
    }

    public List<DriverResponseDTO> getAllDrivers() {
        log.debug("Fetching all drivers");
        List<Driver> drivers = driverRepository.findAll();

        return drivers.stream()
                .map(driver -> {
                    DriverResponseDTO dto = driverMapper.toResponseDTO(driver);
                    long deliveryCount = deliveryRepository.countByDriverId(driver.getId());
                    dto.setDeliveryCount(deliveryCount);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<DriverResponseDTO> getAvailableDrivers() {
        log.debug("Fetching available drivers");
        List<Driver> drivers = driverRepository.findByStatusOrderByHireDateAsc("свободен");

        return drivers.stream()
                .map(driver -> {
                    DriverResponseDTO dto = driverMapper.toResponseDTO(driver);
                    dto.setDeliveryCount(0L);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<DriverResponseDTO> getDriversByStatus(String status) {
        log.debug("Fetching drivers with status: {}", status);
        List<Driver> drivers = driverRepository.findByStatus(status);

        return drivers.stream()
                .map(driver -> {
                    DriverResponseDTO dto = driverMapper.toResponseDTO(driver);
                    long deliveryCount = deliveryRepository.countByDriverId(driver.getId());
                    dto.setDeliveryCount(deliveryCount);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<DriverResponseDTO> getDriversWithDeliveryCount() {
        log.debug("Fetching drivers with delivery count");
        List<Object[]> results = driverRepository.findDriversWithDeliveryCount();

        return results.stream()
                .map(result -> {
                    Driver driver = (Driver) result[0];
                    Long deliveryCount = (Long) result[1];
                    DriverResponseDTO dto = driverMapper.toResponseDTO(driver);
                    dto.setDeliveryCount(deliveryCount);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public DriverResponseDTO updateDriverStatus(Long id, UpdateDriverStatusDTO request) {
        log.info("Updating driver {} status to: {}", id, request.getStatus());

        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + id));

        driverMapper.updateDriverStatus(driver, request);
        Driver updated = driverRepository.save(driver);
        log.info("Driver {} status updated to: {}", id, updated.getStatus());

        DriverResponseDTO response = driverMapper.toResponseDTO(updated);
        long deliveryCount = deliveryRepository.countByDriverId(updated.getId());
        response.setDeliveryCount(deliveryCount);

        return response;
    }

    @Transactional
    public void deleteDriver(Long id) {
        log.info("Deleting driver: {}", id);

        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + id));

        // Проверяем, есть ли активные доставки
        long activeDeliveries = deliveryRepository.countByDriverIdAndStatusIn(id, List.of("assigned", "in_transit"));
        if (activeDeliveries > 0) {
            throw new RuntimeException("Cannot delete driver with " + activeDeliveries + " active deliveries");
        }

        driverRepository.delete(driver);
        log.info("Driver {} deleted successfully", id);
    }
}