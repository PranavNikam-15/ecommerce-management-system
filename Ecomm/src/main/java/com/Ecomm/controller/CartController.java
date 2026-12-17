package com.Ecomm.controller;

import com.Ecomm.dto.cart.AddToCartRequestDTO;
import com.Ecomm.dto.cart.CartResponseDTO;
import com.Ecomm.dto.cart.UpdateCartItemRequestDTO;
import com.Ecomm.dto.order.OrderResponseDTO;
import com.Ecomm.model.User;
import com.Ecomm.service.CartService;
import com.Ecomm.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<CartResponseDTO> getCart(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(cartService.getCart(user));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponseDTO> addItem(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddToCartRequestDTO request) {

        return ResponseEntity.ok(cartService.addItem(user, request));
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponseDTO> updateItem(
            @AuthenticationPrincipal User user,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequestDTO request) {

        return ResponseEntity
            .ok(cartService.updateItem(
                user, productId,
                request.getQuantity())
            );
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponseDTO> removeItem(
            @AuthenticationPrincipal User user, @PathVariable Long productId) {

        return ResponseEntity.ok(cartService.removeItem(user, productId));
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal User user) {

        cartService.clearCart(user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponseDTO> checkout(@AuthenticationPrincipal User user) {
        return new ResponseEntity<>(orderService.checkoutCart(user), HttpStatus.CREATED);
    }
}