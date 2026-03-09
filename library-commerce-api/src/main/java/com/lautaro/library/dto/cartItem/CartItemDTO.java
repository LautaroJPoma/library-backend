package com.lautaro.library.dto.cartItem;

import com.lautaro.library.dto.post.PostSmallDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CartItemDTO {

    private Long id;
    private PostSmallDTO post;
    private Integer quantity;
}
