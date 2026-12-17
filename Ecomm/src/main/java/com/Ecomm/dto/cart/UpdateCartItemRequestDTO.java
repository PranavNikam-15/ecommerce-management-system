package com.Ecomm.dto.cart;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCartItemRequestDTO {

    @Min(1)
    private int quantity;
}