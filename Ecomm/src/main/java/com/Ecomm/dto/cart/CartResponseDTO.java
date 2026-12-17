package com.Ecomm.dto.cart;


import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CartResponseDTO {

    private List<CartItemsResponseDTO> cartItems = new ArrayList<>();
    private Double totalAmount = 0.0;
}