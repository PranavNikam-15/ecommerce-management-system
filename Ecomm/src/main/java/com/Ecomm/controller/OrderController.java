package com.Ecomm.controller;

import com.Ecomm.dto.order.OrderResponseDTO;
import com.Ecomm.dto.order.UpdateOrderStatusDTO;
import com.Ecomm.model.User;
import com.Ecomm.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // My orders (the logged-in user's own)
    @GetMapping("/my")
    public ResponseEntity<List<OrderResponseDTO>> getMyOrders(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(orderService.getOrdersByUserId(user.getId()));
    }

    // Get order by ID (owner or admin)
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrderById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {

        return ResponseEntity.ok(orderService.getOrderById(user, id));
    }

    // Get all orders (admin only)
    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // Cancel an order (owner or admin)
    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponseDTO> cancelOrder(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {

        return ResponseEntity.ok(orderService.cancelOrder(user, id));
    }

    // Update order status (admin only)
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponseDTO> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusDTO request) {

        return ResponseEntity.ok(
                orderService.updateOrderStatus(id, request.getStatus())
        );
    }
}