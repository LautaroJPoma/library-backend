package com.lautaro.library.dto.cart;

import com.lautaro.library.dto.cartItem.CartItemDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CartDTO {

    private Long id;
    private List<CartItemDTO> items = new ArrayList<>();
    private LocalDateTime createdAt;
}
