package com.lautaro.library.mapper;

import com.lautaro.library.dto.purchase.PurchaseDTO;
import com.lautaro.library.model.Purchase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {PurchaseItemMapper.class})
public interface PurchaseMapper {

    @Mapping(source = "client.id", target = "clientId")
    PurchaseDTO toDTO(Purchase purchase);
}

