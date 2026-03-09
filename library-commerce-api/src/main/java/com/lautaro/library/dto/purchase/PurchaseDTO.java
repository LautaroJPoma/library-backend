package com.lautaro.library.dto.purchase;

import com.lautaro.library.dto.purchaseItem.PurchaseItemDTO;
import com.lautaro.library.model.Purchase;
import com.lautaro.library.model.enums.PaymentMethod;
import com.lautaro.library.model.enums.PurchaseStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PurchaseDTO {

    private Long id;
    private Long clientId;
    private LocalDateTime createdAt;
    private BigDecimal total;
    private PurchaseStatus status;
    private List<PurchaseItemDTO> items;
    private PaymentMethod paymentMethod;
    private LocalDateTime paidAt;
    private LocalDateTime cancelledAt;
    private String numberOrder;
}
