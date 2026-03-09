package com.lautaro.library.mapper;

import com.lautaro.library.dto.cart.CartDTO;
import com.lautaro.library.model.Cart;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {CartItemMapper.class})
public interface CartMapper {

    CartDTO toDTO(Cart cart);
}
