package com.lautaro.library.controller;

import com.lautaro.library.dto.purchase.PaymentRequestDTO;
import com.lautaro.library.dto.purchase.PurchaseDTO;
import com.lautaro.library.service.PurchaseService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller responsible for purchase lifecycle operations.
 *
 * <p>Allows authenticated users to view, pay and cancel their purchases.</p>
 */
@RestController
@Validated
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService service;

    /**
     * Retrieves all purchases belonging to the authenticated user.
     *
     * <p>Results are returned in a paginated format.</p>
     *
     * @param pageable pagination information
     * @return page of {@link PurchaseDTO} representing the user's purchases
     */
    @GetMapping("/me")
    public ResponseEntity<Page<PurchaseDTO>> getMyPurchases(Pageable pageable) {
        return ResponseEntity.ok(service.getCurrentUserPurchases(pageable));
    }

    /**
     * Retrieves a specific purchase belonging to the authenticated user.
     *
     * <p>The purchase must belong to the user making the request.</p>
     *
     * @param id purchase ID
     * @return {@link PurchaseDTO} representing the purchase
     */
    @GetMapping("/me/{id}")
    public ResponseEntity<PurchaseDTO> getMyPurchase(@Positive @PathVariable Long id) {
        return ResponseEntity.ok(service.getCurrentUserPurchaseById(id));
    }

    /**
     * Marks a purchase as paid.
     *
     * <p>The purchase must belong to the authenticated user
     * and be in PENDING status.</p>
     *
     * @param id purchase ID
     * @param dto payment information
     */
    @PostMapping("/me/{id}/pay")
    public ResponseEntity<Void> pay(@Positive @PathVariable Long id, @Validated @RequestBody PaymentRequestDTO dto) {
        service.pay(id, dto);
        return ResponseEntity.ok().build();
    }

    /**
     * Cancels a purchase and restores stock.
     *
     * <p>The purchase must belong to the authenticated user
     * and be in PENDING status.</p>
     *
     * @param id purchase ID
     */
    @PostMapping("/me/{id}/cancel")
    public ResponseEntity<Void> cancel(@Positive @PathVariable Long id) {
        service.cancel(id);
        return ResponseEntity.ok().build();
    }
}