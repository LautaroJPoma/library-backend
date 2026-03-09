package com.lautaro.library.mapper;

import com.lautaro.library.dto.purchaseItem.PurchaseItemDTO;
import com.lautaro.library.model.PurchaseItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {PostMapper.class})
public interface PurchaseItemMapper {

    PurchaseItemDTO toDTO(PurchaseItem purchaseItem);
}
