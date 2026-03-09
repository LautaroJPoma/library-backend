package com.lautaro.library.dto.purchaseItem;

import com.lautaro.library.dto.post.PostSmallDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PurchaseItemDTO {

    private Long id;
    private PostSmallDTO post;
    private Integer quantity;
    private BigDecimal price;

}
