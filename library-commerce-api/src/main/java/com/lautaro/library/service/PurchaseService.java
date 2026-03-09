package com.lautaro.library.service;

import com.lautaro.library.dto.purchase.PaymentRequestDTO;
import com.lautaro.library.dto.purchase.PurchaseDTO;
import com.lautaro.library.exception.ResourseNotFoundException;
import com.lautaro.library.mapper.PurchaseMapper;
import com.lautaro.library.model.*;
import com.lautaro.library.model.enums.PurchaseStatus;
import com.lautaro.library.repository.PurchaseRepository;
import com.lautaro.library.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service responsible for managing Purchase lifecycle operations.
 *
 * <p>Handles retrieval, payment and cancellation of purchases,
 * ensuring ownership validation and business rule enforcement.</p>
 */
@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final PurchaseMapper purchaseMapper;
    private final UserRepository userRepository;

    /**
     * Retrieves the currently authenticated user.
     *
     * @return authenticated {@link User}
     * @throws ResourseNotFoundException if the user does not exist
     */
    private User getCurrentUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourseNotFoundException("Usuario no encontrado"));
    }

    /**
     * Retrieves a purchase by ID.
     *
     * @param id purchase ID
     * @return {@link Purchase}
     * @throws ResourseNotFoundException if the purchase does not exist
     */
    private Purchase getPurchaseOrThrow(Long id) {

        return purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("Purchase no encontrado"));
    }

    /**
     * Validates that the purchase belongs to the given user.
     *
     * @param purchase the purchase to validate
     * @param user the authenticated user
     * @throws AccessDeniedException if the purchase does not belong to the user
     */
    private void validateOwnership(Purchase purchase, User user) {

        if (!purchase.getClient().getId().equals(user.getId())) {
            throw new AccessDeniedException("No tenés permisos sobre esta compra");
        }
    }

    /**
     * Retrieves all purchases belonging to the authenticated user.
     *
     * @param pageable pagination information
     * @return page of {@link PurchaseDTO}
     */
    public Page<PurchaseDTO> getCurrentUserPurchases(Pageable pageable) {

        User user = getCurrentUser();

        return purchaseRepository
                .findByClientId(user.getId(), pageable)
                .map(purchaseMapper::toDTO);
    }

    /**
     * Retrieves a specific purchase belonging to the authenticated user.
     *
     * @param id purchase ID
     * @return {@link PurchaseDTO}
     * @throws AccessDeniedException if the purchase does not belong to the user
     */
    public PurchaseDTO getCurrentUserPurchaseById(Long id) {

        User user = getCurrentUser();
        Purchase purchase = getPurchaseOrThrow(id);

        validateOwnership(purchase, user);

        return purchaseMapper.toDTO(purchase);
    }

    /**
     * Marks a purchase as paid.
     *
     * <p>The purchase must be in PENDING status in order to be paid.</p>
     *
     * @param purchaseId purchase ID
     * @param dto payment information
     * @throws RuntimeException if the purchase is not in PENDING status
     */
    @Transactional
    public void pay(Long purchaseId, PaymentRequestDTO dto) {

        User user = getCurrentUser();
        Purchase purchase = getPurchaseOrThrow(purchaseId);

        validateOwnership(purchase, user);

        if (purchase.getStatus() != PurchaseStatus.PENDING) {
            throw new RuntimeException("El Purchase no puede ser pagado");
        }

        purchase.setPaymentMethod(dto.getMethod());
        purchase.setPaidAt(LocalDateTime.now());
        purchase.setStatus(PurchaseStatus.PAID);
    }

    /**
     * Cancels a purchase and restores stock.
     *
     * <p>The purchase must be in PENDING status in order to be cancelled.
     * When cancelled, the stock of each associated post is restored.</p>
     *
     * @param purchaseId purchase ID
     * @throws RuntimeException if the purchase is not in PENDING status
     */
    @Transactional
    public void cancel(Long purchaseId) {

        User user = getCurrentUser();
        Purchase purchase = getPurchaseOrThrow(purchaseId);

        validateOwnership(purchase, user);

        if (purchase.getStatus() != PurchaseStatus.PENDING) {
            throw new RuntimeException("El Purchase no puede ser cancelado");
        }

        for (PurchaseItem item : purchase.getItems()) {
            Post post = item.getPost();
            post.setStock(post.getStock() + item.getQuantity());
        }

        purchase.setCancelledAt(LocalDateTime.now());
        purchase.setStatus(PurchaseStatus.CANCELLED);
    }
}
