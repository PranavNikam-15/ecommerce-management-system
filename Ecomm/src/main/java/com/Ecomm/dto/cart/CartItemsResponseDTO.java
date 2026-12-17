package com.Ecomm.dto.cart;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItemsResponseDTO {

    private Long productId;
    private String productName;
    private Double unitPrice;
    private int quantity;
    private Double subtotal;
}