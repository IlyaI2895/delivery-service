package by.step.deliveryservice.service;

import by.step.deliveryservice.client.OrderServiceFeignClient;
import by.step.deliveryservice.dto.AssignDeliveryRequestDTO;
import by.step.deliveryservice.dto.DeliveryResponseDTO;
import by.step.deliveryservice.dto.UpdateDeliveryStatusDTO;
import by.step.deliveryservice.dto.UpdateOrderStatusRequest;
import by.step.deliveryservice.entity.Delivery;
import by.step.deliveryservice.entity.Driver;
import by.step.deliveryservice.exeption.ResourceNotFoundException;
import by.step.deliveryservice.mapper.DeliveryMapper;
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
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final DriverRepository driverRepository;
    private final DeliveryMapper deliveryMapper;
    private final OrderServiceFeignClient orderServiceFeignClient;

    @Transactional
    public DeliveryResponseDTO assignDelivery(AssignDeliveryRequestDTO request) {
        log.info("Assigning delivery for order: {} to driver: {}", request.getOrderId(), request.getDriverId());

        // Проверяем, нет ли уже доставки для этого заказа
        if (deliveryRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new RuntimeException("Delivery already assigned for order: " + request.getOrderId());
        }

        // Проверяем существование заказа через Feign Client
        try {
            orderServiceFeignClient.getOrder(request.getOrderId());
        } catch (Exception e) {
            throw new RuntimeException("Order not found: " + request.getOrderId());
        }

        // Получаем водителя
        Driver driver = driverRepository.findById(request.getDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + request.getDriverId()));

        // Проверяем, свободен ли водитель
        if (!"свободен".equals(driver.getStatus())) {
            throw new RuntimeException("Driver is not available. Current status: " + driver.getStatus());
        }

        // Создаем доставку
        Delivery delivery = deliveryMapper.toEntity(request);
        delivery.setOrderId(request.getOrderId());
        delivery.setDriverId(request.getDriverId());

        // Обновляем статус водителя
        driver.setStatus("в дороге");
        driver.setUpdatedAt(LocalDateTime.now());
        driverRepository.save(driver);

        Delivery saved = deliveryRepository.save(delivery);
        log.info("Delivery assigned with id: {} for order: {}", saved.getId(), request.getOrderId());

        return deliveryMapper.toResponseDTO(saved);
    }


    public DeliveryResponseDTO getDelivery(Long id) {
        log.debug("Fetching delivery with id: {}", id);
        Delivery delivery = deliveryRepository.findByIdWithDriver(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found: " + id));
        return deliveryMapper.toResponseDTO(delivery);
    }

    public DeliveryResponseDTO getDeliveryByOrder(Long orderId) {
        log.debug("Fetching delivery for order: {}", orderId);
        Delivery delivery = deliveryRepository.findByOrderIdWithDriver(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found for order: " + orderId));
        return deliveryMapper.toResponseDTO(delivery);
    }

    public List<DeliveryResponseDTO> getDeliveriesByDriver(Long driverId) {
        log.debug("Fetching deliveries for driver: {}", driverId);
        return deliveryRepository.findByDriverId(driverId).stream()
                .map(deliveryMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public List<DeliveryResponseDTO> getAllDeliveries() {
        log.debug("Fetching all deliveries");
        return deliveryRepository.findAll().stream()
                .map(deliveryMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public List<DeliveryResponseDTO> getDeliveriesByStatus(String status) {
        log.debug("Fetching deliveries with status: {}", status);
        return deliveryRepository.findByStatus(status).stream()
                .map(deliveryMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public List<DeliveryResponseDTO> getActiveDeliveries() {
        log.debug("Fetching active deliveries");
        return deliveryRepository.findActiveDeliveries().stream()
                .map(deliveryMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public DeliveryResponseDTO updateDeliveryStatus(Long id, UpdateDeliveryStatusDTO request) {
        log.info("Updating delivery {} status to: {}", id, request.getStatus());

        Delivery delivery = deliveryRepository.findByIdWithDriver(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found: " + id));

        String oldStatus = delivery.getStatus();
        String newStatus = request.getStatus();

        delivery.setStatus(newStatus);

        if (request.getNotes() != null) {
            delivery.setNotes(request.getNotes());
        }

        // Обновляем время начала/завершения
        if ("in_transit".equals(newStatus) && delivery.getStartedAt() == null) {
            delivery.setStartedAt(LocalDateTime.now());
            log.info("Delivery {} started at: {}", id, delivery.getStartedAt());
        } else if (("delivered".equals(newStatus) || "failed".equals(newStatus) || "canceled".equals(newStatus))
                && delivery.getCompletedAt() == null) {
            delivery.setCompletedAt(LocalDateTime.now());
            log.info("Delivery {} completed at: {} with status: {}", id, delivery.getCompletedAt(), newStatus);

            // Освобождаем водителя
            Driver driver = driverRepository.findById(delivery.getDriverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
            driver.setStatus("свободен");
            driver.setUpdatedAt(LocalDateTime.now());
            driverRepository.save(driver);
            log.info("Driver {} is now free", driver.getId());

            // Обновляем статус заказа через Feign Client
            if ("delivered".equals(newStatus)) {
                try {
                    UpdateOrderStatusRequest statusRequest = new UpdateOrderStatusRequest();
                    statusRequest.setStatus("delivered");
                    orderServiceFeignClient.updateOrderStatus(delivery.getOrderId(), statusRequest);
                    log.info("Order {} status updated to delivered", delivery.getOrderId());
                } catch (Exception e) {
                    log.error("Failed to update order status: {}", e.getMessage());
                }
            }
        }

        delivery.setUpdatedAt(LocalDateTime.now());
        Delivery updated = deliveryRepository.save(delivery);

        log.info("Delivery {} status updated from {} to {}", id, oldStatus, newStatus);
        return deliveryMapper.toResponseDTO(updated);
    }

    @Transactional
    public void startDelivery(Long id) {
        log.info("Starting delivery: {}", id);

        int updated = deliveryRepository.startDelivery(id);
        if (updated == 0) {
            throw new RuntimeException("Failed to start delivery. Make sure delivery exists and status is 'assigned'");
        }

        log.info("Delivery {} started successfully", id);
    }

    @Transactional
    public void completeDelivery(Long id) {
        log.info("Completing delivery: {}", id);

        int updated = deliveryRepository.completeDelivery(id);
        if (updated == 0) {
            throw new RuntimeException("Failed to complete delivery. Make sure delivery exists and status is 'assigned' or 'in_transit'");
        }

        // Получаем доставку для освобождения водителя
        Delivery delivery = deliveryRepository.findById(id).orElse(null);
        if (delivery != null) {
            Driver driver = driverRepository.findById(delivery.getDriverId()).orElse(null);
            if (driver != null) {
                driver.setStatus("свободен");
                driver.setUpdatedAt(LocalDateTime.now());
                driverRepository.save(driver);
            }

            // Обновляем статус заказа
            try {
                UpdateOrderStatusRequest statusRequest = new UpdateOrderStatusRequest();
                statusRequest.setStatus("delivered");
                orderServiceFeignClient.updateOrderStatus(delivery.getOrderId(), statusRequest);
            } catch (Exception e) {
                log.error("Failed to update order status: {}", e.getMessage());
            }
        }

        log.info("Delivery {} completed successfully", id);
    }

    @Transactional
    public void cancelDelivery(Long id) {
        log.info("Cancelling delivery: {}", id);

        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found: " + id));

        if ("delivered".equals(delivery.getStatus())) {
            throw new RuntimeException("Cannot cancel already delivered delivery");
        }

        delivery.setStatus("canceled");
        delivery.setCompletedAt(LocalDateTime.now());
        delivery.setUpdatedAt(LocalDateTime.now());
        deliveryRepository.save(delivery);

        // Освобождаем водителя
        Driver driver = driverRepository.findById(delivery.getDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        driver.setStatus("свободен");
        driver.setUpdatedAt(LocalDateTime.now());
        driverRepository.save(driver);

        log.info("Delivery {} cancelled successfully", id);
    }
}