package by.step.deliveryservice.controller;

import by.step.deliveryservice.dto.CreateDriverRequestDTO;
import by.step.deliveryservice.dto.DriverResponseDTO;
import by.step.deliveryservice.dto.UpdateDriverStatusDTO;
import by.step.deliveryservice.service.DriverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @PostMapping
    public ResponseEntity<DriverResponseDTO> createDriver(@Valid @RequestBody CreateDriverRequestDTO request) {
        DriverResponseDTO created = driverService.createDriver(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DriverResponseDTO> getDriver(@PathVariable Long id) {
        return ResponseEntity.ok(driverService.getDriver(id));
    }

    @GetMapping
    public ResponseEntity<List<DriverResponseDTO>> getAllDrivers() {
        return ResponseEntity.ok(driverService.getAllDrivers());
    }

    @GetMapping("/available")
    public ResponseEntity<List<DriverResponseDTO>> getAvailableDrivers() {
        return ResponseEntity.ok(driverService.getAvailableDrivers());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<DriverResponseDTO>> getDriversByStatus(@PathVariable String status) {
        return ResponseEntity.ok(driverService.getDriversByStatus(status));
    }

    @GetMapping("/with-delivery-count")
    public ResponseEntity<List<DriverResponseDTO>> getDriversWithDeliveryCount() {
        return ResponseEntity.ok(driverService.getDriversWithDeliveryCount());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<DriverResponseDTO> updateDriverStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDriverStatusDTO request) {
        return ResponseEntity.ok(driverService.updateDriverStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(@PathVariable Long id) {
        driverService.deleteDriver(id);
        return ResponseEntity.noContent().build();
    }
}