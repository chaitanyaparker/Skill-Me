package com.example.internship.Service;

import com.example.internship.entity.CustomerOrder;
import com.example.internship.entity.OrderItem;
import com.example.internship.entity.Product;

import com.example.internship.repository.OrderRepository;
import com.example.internship.repository.ProductRepository;

import com.example.internship.exception.ResourceNotFoundException;
import com.example.internship.exception.InsufficientStockException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderService(ProductRepository productRepository,
                        OrderRepository orderRepository) {

        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public CustomerOrder placeOrder(List<OrderItem> requestedItems) {

        if (requestedItems == null || requestedItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain at least one product"
            );
        }

        CustomerOrder order = new CustomerOrder();

        order.setOrderDate(LocalDateTime.now());
        order.setStatus("CONFIRMED");

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem requested : requestedItems) {

            if (requested.getProduct() == null ||
                    requested.getProduct().getId() == null) {
                throw new IllegalArgumentException(
                        "Product ID is required"
                );
            }

            if (requested.getQuantity() == null ||
                    requested.getQuantity() <= 0) {
                throw new IllegalArgumentException(
                        "Quantity must be greater than zero"
                );
            }

            Product product = productRepository.findById(
                    requested.getProduct().getId()
            ).orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Product not found with ID: " +
                                    requested.getProduct().getId()
                    )
            );

            int quantity = requested.getQuantity();

            // Check available stock
            if (product.getStockQuantity() < quantity) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " +
                                product.getName()
                );
            }

            // Reduce stock
            product.setStockQuantity(
                    product.getStockQuantity() - quantity
            );

            productRepository.save(product);

            // Create order item
            OrderItem item = new OrderItem(
                    product,
                    quantity,
                    product.getPrice()
            );

            order.addItem(item);

            // Calculate total amount
            total = total.add(
                    product.getPrice().multiply(
                            BigDecimal.valueOf(quantity)
                    )
            );
        }

        order.setTotalAmount(total);

        return orderRepository.save(order);
    }

    public CustomerOrder getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with ID: " + id
                        )
                );
    }
}
