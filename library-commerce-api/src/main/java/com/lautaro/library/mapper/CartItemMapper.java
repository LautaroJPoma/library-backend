package com.lautaro.library.mapper;

import com.lautaro.library.dto.cartItem.CartItemDTO;
import com.lautaro.library.model.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {PostMapper.class})
public interface CartItemMapper {

    @Mapping(source = "post", target = "post")
    CartItemDTO toDTO(CartItem cartItem);
}

