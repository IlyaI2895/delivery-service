package by.step.deliveryservice.controller;


import by.step.deliveryservice.dto.AssignDeliveryRequestDTO;
import by.step.deliveryservice.dto.DeliveryResponseDTO;
import by.step.deliveryservice.dto.UpdateDeliveryStatusDTO;
import by.step.deliveryservice.service.DeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping("/assign")
    public ResponseEntity<DeliveryResponseDTO> assignDelivery(@Valid @RequestBody AssignDeliveryRequestDTO request) {
        DeliveryResponseDTO assigned = deliveryService.assignDelivery(request);
        return new ResponseEntity<>(assigned, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeliveryResponseDTO> getDelivery(@PathVariable Long id) {
        return ResponseEntity.ok(deliveryService.getDelivery(id));
    }

    @GetMapping
    public ResponseEntity<List<DeliveryResponseDTO>> getAllDeliveries() {
        return ResponseEntity.ok(deliveryService.getAllDeliveries());
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<DeliveryResponseDTO> getDeliveryByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(deliveryService.getDeliveryByOrder(orderId));
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<DeliveryResponseDTO>> getDeliveriesByDriver(@PathVariable Long driverId) {
        return ResponseEntity.ok(deliveryService.getDeliveriesByDriver(driverId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<DeliveryResponseDTO>> getDeliveriesByStatus(@PathVariable String status) {
        return ResponseEntity.ok(deliveryService.getDeliveriesByStatus(status));
    }

    @GetMapping("/active")
    public ResponseEntity<List<DeliveryResponseDTO>> getActiveDeliveries() {
        return ResponseEntity.ok(deliveryService.getActiveDeliveries());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<DeliveryResponseDTO> updateDeliveryStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeliveryStatusDTO request) {
        return ResponseEntity.ok(deliveryService.updateDeliveryStatus(id, request));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Void> startDelivery(@PathVariable Long id) {
        deliveryService.startDelivery(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Void> completeDelivery(@PathVariable Long id) {
        deliveryService.completeDelivery(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelDelivery(@PathVariable Long id) {
        deliveryService.cancelDelivery(id);
        return ResponseEntity.noContent().build();
    }
}