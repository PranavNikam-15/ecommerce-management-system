package com.Ecomm.service;

import com.Ecomm.dto.order.OrderLine;
import com.Ecomm.dto.order.OrderItemsResponseDTO;
import com.Ecomm.dto.order.OrderResponseDTO;
import com.Ecomm.exception.InsufficientStockException;
import com.Ecomm.exception.ResourceNotFoundException;
import com.Ecomm.model.*;
import com.Ecomm.repo.CartRepo;
import com.Ecomm.repo.OrderRepo;
import com.Ecomm.repo.ProductRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepo orderRepo;
    private final CartRepo cartRepo;
    private final ProductRepo productRepo;

    // one product + quantity


    // ---------- Checkout: cart -> order ----------
    @Transactional
    public OrderResponseDTO checkoutCart(User user) {

        Cart cart = cartRepo.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException("Cart is empty!"));

        if(cart.getCartItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty!");
        }

        List<OrderLine> lines = new ArrayList<>();
        for(CartItems ci : cart.getCartItems()) {
            lines.add(new OrderLine(ci.getProduct().getId(), ci.getQuantity()));
        }

        Order saved = placeOrder(user, lines);

        // same transaction: if placeOrder fails, the cart stays untouched
        cart.getCartItems().clear();

        return mapToOrderResponseDTO(saved);
    }

    // ---------- Order builder ----------
    private Order placeOrder(User user, List<OrderLine> lines) {

        // lock rows in a fixed order so two buyers cannot deadlock
        lines.sort(Comparator.comparing(OrderLine::getProductId));

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        double totalPrice = 0.0;
        List<OrderItems> orderItemsList = new ArrayList<>();

        for(OrderLine line : lines) {

            // locks the product row until this transaction ends
            Product product = productRepo
                    .findByIdForUpdate(line.getProductId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Product Not Found!")
                    );

            if(product.getStock() < line.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product : " + product.getName());
            }

            totalPrice += product.getPrice() * line.getQuantity();

            OrderItems orderItem = new OrderItems();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setPrice(product.getPrice());      // UNIT price, frozen now
            orderItem.setQuantity(line.getQuantity());
            orderItemsList.add(orderItem);

            // managed entity: saved automatically at commit
            product.setStock(product.getStock() - line.getQuantity());
        }

        order.setTotalAmount(totalPrice);
        order.setOrderItems(orderItemsList);

        return orderRepo.save(order);
    }

    // ---------- Get order by ID (owner or admin) ----------
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(User user, Long orderId) {
        return mapToOrderResponseDTO(findOwnedOrder(user, orderId));
    }

    // ---------- Get all orders (admin) ----------
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {

        List<Order> orders = orderRepo.findAll();
        List<OrderResponseDTO> responses = new ArrayList<>();

        for (Order order : orders) {
            responses.add(mapToOrderResponseDTO(order));
        }

        return responses;
    }

    // ---------- Get orders of one user ----------
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getOrdersByUserId(Long userId) {

        List<Order> orders = orderRepo.findByUserId(userId);
        List<OrderResponseDTO> responses = new ArrayList<>();

        for(Order order : orders) {
            responses.add(mapToOrderResponseDTO(order));
        }

        return responses;
    }

    // ---------- Cancel order (owner or admin) ----------
    @Transactional
    public OrderResponseDTO cancelOrder(User user, Long orderId) {

        Order order = findOwnedOrder(user, orderId);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending orders can be cancelled!");
        }

        restoreStock(order);

        order.setStatus(OrderStatus.CANCELLED);
        Order updatedOrder = orderRepo.save(order);

        return mapToOrderResponseDTO(updatedOrder);
    }

    // ---------- Update order status (admin) ----------
    @Transactional
    public OrderResponseDTO updateOrderStatus(
            Long orderId, OrderStatus newStatus) {

        Order order = orderRepo.findById(orderId)
             .orElseThrow(() ->
                        new ResourceNotFoundException("Order Not Found!")
             );

        if(newStatus == null) {
            throw new IllegalArgumentException("New status is required!");
        }

        if(newStatus == OrderStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Use cancelOrder() to cancel an order!");
        }

        if(order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending orders can be updated!");
        }

        if(newStatus != OrderStatus.CONFIRMED
                && newStatus != OrderStatus.FAILED) {
            restoreStock(order);
            throw new IllegalArgumentException("Invalid status transition!");
        }

        order.setStatus(newStatus);

        Order updatedOrder = orderRepo.save(order);
        return mapToOrderResponseDTO(updatedOrder);
    }

    // ---------- Called by PaymentService (Razorpay) ----------
    @Transactional
    public void markPaid(Long orderId) {

        Order order = orderRepo.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order Not Found!")
                );

        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.CONFIRMED);
        }
    }

    @Transactional
    public void markPaymentFailed(Long orderId) {

        Order order = orderRepo.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order Not Found!")
                );

        if (order.getStatus() == OrderStatus.PENDING) {
            restoreStock(order);
            order.setStatus(OrderStatus.FAILED);
        }
    }

    // ---------- Helpers ----------

    // atomic update in the database
    private void restoreStock(Order order) {
        for (OrderItems item : order.getOrderItems()) {
            productRepo.increaseStock(
                    item.getProduct().getId(),
                    item.getQuantity()
            );
        }
    }

    private Order findOwnedOrder(User user, Long orderId) {

        Order order = orderRepo.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order Not Found!")
                );

        boolean admin = user.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!admin && !Objects.equals(order.getUser().getId(), user.getId())) {
            // 404 instead of 403, so the ID's existence is not revealed
            throw new ResourceNotFoundException("Order Not Found!");
        }

        return order;
    }

    private OrderResponseDTO mapToOrderResponseDTO(Order order) {

        OrderResponseDTO response = new OrderResponseDTO();

        response.setId(order.getId());
        response.setUserId(order.getUser().getId());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setOrderDate(order.getOrderDate());

        List<OrderItemsResponseDTO> itemResponses = new ArrayList<>();

        for (OrderItems item : order.getOrderItems()) {

            OrderItemsResponseDTO itemResponse = new OrderItemsResponseDTO();

            itemResponse.setId(item.getId());
            itemResponse.setProductId(item.getProduct().getId());
            itemResponse.setProductName(item.getProduct().getName());
            itemResponse.setPrice(item.getPrice());
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setSubtotal(item.getPrice() * item.getQuantity());

            itemResponses.add(itemResponse);
        }

        response.setOrderItems(itemResponses);
        return response;
    }
}