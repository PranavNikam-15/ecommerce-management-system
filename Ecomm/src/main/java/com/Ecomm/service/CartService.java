package com.Ecomm.service;

import com.Ecomm.dto.cart.AddToCartRequestDTO;
import com.Ecomm.dto.cart.CartItemsResponseDTO;
import com.Ecomm.dto.cart.CartResponseDTO;
import com.Ecomm.exception.InsufficientStockException;
import com.Ecomm.exception.ResourceNotFoundException;
import com.Ecomm.model.Cart;
import com.Ecomm.model.CartItems;
import com.Ecomm.model.Product;
import com.Ecomm.model.User;
import com.Ecomm.repo.CartRepo;
import com.Ecomm.repo.ProductRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepo cartRepo;
    private final ProductRepo productRepo;

    @Transactional
    public CartResponseDTO addItem(User user, AddToCartRequestDTO req) {

        Cart cart = getOrCreateCart(user);

        Product product = productRepo
            .findById(req.getProductId())
            .orElseThrow(() ->
                new ResourceNotFoundException("Product Not Found!")
            );

        CartItems item = findItem(cart, product.getId());
        int newQty = (item == null ? 0 : item.getQuantity()) + req.getQuantity();

        if (product.getStock() < newQty) {
            throw new InsufficientStockException(
                "Insufficient stock for product : " + product.getName());
        }

        if (item == null) {
            item = new CartItems();
            item.setCart(cart);
            item.setProduct(product);
            cart.getCartItems().add(item);
        }
        item.setQuantity(newQty);

        return mapToCartResponseDTO(cart);
    }

    @Transactional
    public CartResponseDTO updateItem(User user, Long productId, int quantity) {

        Cart cart = getOrCreateCart(user);
        CartItems item = findItem(cart, productId);

        if (item == null) {
            throw new ResourceNotFoundException(
                "Item not found in cart!"
            );
        }

        if (item.getProduct().getStock() < quantity) {
            throw new InsufficientStockException(
                "Insufficient stock for product : " + item.getProduct().getName());
        }

        item.setQuantity(quantity);
        return mapToCartResponseDTO(cart);
    }

    @Transactional
    public CartResponseDTO removeItem(User user, Long productId) {

        Cart cart = getOrCreateCart(user);
        cart.getCartItems().removeIf(i -> i.getProduct().getId().equals(productId));
        return mapToCartResponseDTO(cart);
    }

    @Transactional
    public void clearCart(User user) {
        getOrCreateCart(user).getCartItems().clear();
    }

    @Transactional(readOnly = true)
    public CartResponseDTO getCart(User user) {
        return cartRepo.findByUserId(user.getId())
                .map(this::mapToCartResponseDTO)
                .orElseGet(CartResponseDTO::new);
    }

    // ---- helpers ----

    private Cart getOrCreateCart(User user) {
        return cartRepo
            .findByUserId(user.getId())
            .orElseGet(() -> {
                Cart cart = new Cart();
                cart.setUser(user);
                return cartRepo.save(cart);
            });
    }

    private CartItems findItem(Cart cart, Long productId) {

        for(CartItems item : cart.getCartItems()) {
            if (item.getProduct().getId().equals(productId)) {
                return item;
            }
        }
        return null;
    }

    private CartResponseDTO mapToCartResponseDTO(Cart cart) {

        CartResponseDTO response = new CartResponseDTO();
        List<CartItemsResponseDTO> list = new ArrayList<>();

        double total = 0.0;

        for (CartItems item : cart.getCartItems()) {

            CartItemsResponseDTO dto = new CartItemsResponseDTO();
            double unit = item.getProduct().getPrice();
            double subtotal = unit * item.getQuantity();

            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setUnitPrice(unit);
            dto.setQuantity(item.getQuantity());
            dto.setSubtotal(subtotal);

            total += subtotal;
            list.add(dto);
        }

        response.setCartItems(list);
        response.setTotalAmount(total);
        return response;
    }
}