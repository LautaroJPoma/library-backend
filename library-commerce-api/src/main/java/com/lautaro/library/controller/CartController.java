package com.lautaro.library.controller;

import com.lautaro.library.dto.cart.CartDTO;
import com.lautaro.library.dto.cartItem.CartItemCreateDTO;
import com.lautaro.library.dto.cartItem.CartItemDTO;
import com.lautaro.library.dto.cartItem.CartItemUpdateDTO;
import com.lautaro.library.dto.purchase.PurchaseDTO;
import com.lautaro.library.service.CartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller responsible for managing the authenticated user's shopping cart.
 *
 * <p>This controller provides endpoints to:
 * <ul>
 *     <li>Retrieve the current cart</li>
 *     <li>Add, update and remove cart items</li>
 *     <li>Clear the cart</li>
 *     <li>Process checkout</li>
 * </ul>
 *
 * <p>All operations are restricted to the currently authenticated user.</p>
 */
@RestController
@Validated
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService service;

    /**
     * Retrieves the current authenticated user's cart.
     *
     * @return {@link CartDTO} representing the user's cart
     */
    @GetMapping("/me")
    public ResponseEntity<CartDTO> getCart() {
        return ResponseEntity.ok(service.getCurrentCart());
    }

    /**
     * Adds a post to the authenticated user's cart.
     *
     * <p>If the post already exists in the cart, its quantity is increased.</p>
     *
     * @param dto contains post ID and quantity
     * @return created {@link CartItemDTO}
     */
    @PostMapping("/me/items")
    public ResponseEntity<CartItemDTO> addItem(@Valid @RequestBody CartItemCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addItem(dto));
    }

    /**
     * Updates the quantity of a cart item.
     *
     * @param itemId cart item ID
     * @param dto contains the new quantity
     * @return updated {@link CartItemDTO}
     */
    @PutMapping("/me/items/{itemId}")
    public ResponseEntity<CartItemDTO> updateItem(@Positive @PathVariable Long itemId,
                                                  @Valid @RequestBody CartItemUpdateDTO dto) {
        return ResponseEntity.ok(service.updateItem(itemId, dto));
    }

    /**
     * Removes a specific item from the authenticated user's cart.
     *
     * @param itemId cart item ID
     */
    @DeleteMapping("/me/items/{itemId}")
    public ResponseEntity<Void> removeItem(@Positive @PathVariable Long itemId) {
        service.removeItem(itemId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Clears all items from the authenticated user's cart.
     */
    @DeleteMapping("/me/clear")
    public ResponseEntity<Void> clearCart() {
        service.clearCart();
        return ResponseEntity.noContent().build();
    }

    /**
     * Processes the checkout operation for the authenticated user.
     *
     * <p>This operation:
     * <ul>
     *     <li>Validates that the cart is not empty</li>
     *     <li>Validates stock availability</li>
     *     <li>Creates a new purchase</li>
     *     <li>Updates stock</li>
     *     <li>Clears the cart</li>
     * </ul>
     *
     * @return {@link PurchaseDTO} representing the created purchase
     */
    @PostMapping("/me/checkout")
    public ResponseEntity<PurchaseDTO> checkout() {
        return ResponseEntity.ok(service.checkout());
    }
}