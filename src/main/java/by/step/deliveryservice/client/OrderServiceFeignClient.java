package by.step.deliveryservice.client;


import by.step.deliveryservice.dto.OrderResponseDTO;
import by.step.deliveryservice.dto.UpdateOrderStatusRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "order-service", url = "${delivery.order-service.url:http://localhost:8080/api/orders}")
public interface OrderServiceFeignClient {

    @GetMapping("/{id}")
    OrderResponseDTO getOrder(@PathVariable("id") Long id);

    @PutMapping("/{id}/status")
    void updateOrderStatus(@PathVariable("id") Long id, @RequestBody UpdateOrderStatusRequest request);

    @GetMapping("/customer/{customerId}")
    List<OrderResponseDTO> getOrdersByCustomer(@PathVariable("customerId") Long customerId);

    @GetMapping("/status/{status}")
    List<OrderResponseDTO> getOrdersByStatus(@PathVariable("status") String status);
}
