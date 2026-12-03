package com.example.internship.controller;

import com.example.internship.Service.OrderService;
import com.example.internship.entity.CustomerOrder;
import com.example.internship.entity.OrderItem;
import com.example.internship.entity.Product;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST: Place an order
    @PostMapping
    public ResponseEntity<CustomerOrder> placeOrder(
            @RequestBody List<OrderItemRequest> requests) {

        List<OrderItem> items = requests.stream()
                .map(request -> {
                    Product product = new Product();
                    product.setId(request.getProductId());

                    return new OrderItem(
                            product,
                            request.getQuantity(),
                            null
                    );
                })
                .toList();

        CustomerOrder order = orderService.placeOrder(items);

        return new ResponseEntity<>(
                order,
                HttpStatus.CREATED
        );
    }

    // GET: Get order by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerOrder> getOrderById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                orderService.getOrderById(id)
        );
    }

    // Request DTO
    public static class OrderItemRequest {

        private Long productId;
        private Integer quantity;

        public OrderItemRequest() {
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}
