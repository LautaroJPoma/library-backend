package com.lautaro.library.service;

import com.lautaro.library.dto.cart.CartDTO;
import com.lautaro.library.dto.cartItem.CartItemCreateDTO;
import com.lautaro.library.dto.cartItem.CartItemDTO;
import com.lautaro.library.dto.cartItem.CartItemUpdateDTO;
import com.lautaro.library.dto.purchase.PurchaseDTO;
import com.lautaro.library.exception.ResourseNotFoundException;
import com.lautaro.library.mapper.CartItemMapper;
import com.lautaro.library.mapper.CartMapper;
import com.lautaro.library.mapper.PurchaseMapper;
import com.lautaro.library.model.*;
import com.lautaro.library.model.enums.PurchaseStatus;
import com.lautaro.library.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service responsible for managing the shopping cart lifecycle.
 *
 * <p>This service handles:
 * <ul>
 *   <li>Retrieving the current authenticated user's cart</li>
 *   <li>Adding, updating and removing cart items</li>
 *   <li>Validating stock and post availability</li>
 *   <li>Processing checkout and generating a Purchase</li>
 * </ul>
 *
 * <p>All operations are performed in the context of the currently
 * authenticated user.</p>
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PurchaseRepository purchaseRepository;
    private final PurchaseItemRepository purchaseItemRepository;
    private final CartMapper cartMapper;
    private final CartItemMapper cartItemMapper;
    private final PurchaseMapper purchaseMapper;

    /**
     * Retrieves the currently authenticated user from the security context.
     *
     * @return the authenticated {@link User}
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
     * Retrieves the cart associated with the given user.
     *
     * @param user the authenticated user
     * @return the user's {@link Cart}
     * @throws ResourseNotFoundException if the cart does not exist
     */
    private Cart getCartOrThrow(User user) {

        return cartRepository.findByClientId(user.getId())
                .orElseThrow(() -> new ResourseNotFoundException("Carrito no encontrado"));
    }

    /**
     * Returns the current authenticated user's cart.
     *
     * @return {@link CartDTO} representing the user's cart
     */
    @Transactional
    public CartDTO getCurrentCart() {

        User user = getCurrentUser();
        Cart cart = getCartOrThrow(user);
        return cartMapper.toDTO(cart);
    }

    /**
     * Adds a post to the current user's cart.
     *
     * <p>If the post already exists in the cart, its quantity is increased.
     * The method also validates that the post is active.</p>
     *
     * @param dto contains post ID and quantity
     * @return {@link CartItemDTO} representing the saved cart item
     * @throws ResourseNotFoundException if the post does not exist
     * @throws RuntimeException if the post is not active
     */
    @Transactional
    public CartItemDTO addItem(CartItemCreateDTO dto) {

        User user = getCurrentUser();
        Cart cart = getCartOrThrow(user);

        Post post = postRepository.findById(dto.getPostId())
                .orElseThrow(() -> new ResourseNotFoundException("Post no encontrado"));

        if (!post.getActive()) {
            throw new RuntimeException("El post no está activo");
        }

        CartItem item = cartItemRepository
                .findByCartIdAndPostId(cart.getId(), dto.getPostId())
                .orElse(null);

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setPost(post);
            item.setQuantity(dto.getQuantity());
        } else {
            item.setQuantity(item.getQuantity() + dto.getQuantity());
        }

        return cartItemMapper.toDTO(cartItemRepository.save(item));
    }

    /**
     * Updates the quantity of a cart item.
     *
     * <p>The method ensures that the item belongs to the
     * currently authenticated user's cart.</p>
     *
     * @param itemId the cart item ID
     * @param dto contains the new quantity
     * @return updated {@link CartItemDTO}
     * @throws ResourseNotFoundException if the item does not exist
     * @throws RuntimeException if the item does not belong to the user's cart
     */
    @Transactional
    public CartItemDTO updateItem(Long itemId, CartItemUpdateDTO dto) {

        User user = getCurrentUser();
        Cart cart = getCartOrThrow(user);

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourseNotFoundException("Item no encontrado"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("El item no pertenece a tu carrito");
        }

        item.setQuantity(dto.getQuantity());

        return cartItemMapper.toDTO(cartItemRepository.save(item));
    }

    /**
     * Removes an item from the current user's cart.
     *
     * @param itemId the cart item ID
     * @throws ResourseNotFoundException if the item does not exist
     * @throws RuntimeException if the item does not belong to the user's cart
     */
    @Transactional
    public void removeItem(Long itemId) {

        User user = getCurrentUser();
        Cart cart = getCartOrThrow(user);

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourseNotFoundException("Item no encontrado"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("El item no pertenece a tu carrito");
        }

        cartItemRepository.delete(item);
    }

    /**
     * Clears all items from the current user's cart.
     */
    @Transactional
    public void clearCart() {

        User user = getCurrentUser();
        Cart cart = getCartOrThrow(user);
        cart.getItems().clear();
    }

    /**
     * Processes the checkout operation for the current user's cart.
     *
     * <p>This method performs the following steps:
     * <ul>
     *   <li>Validates that the cart is not empty</li>
     *   <li>Validates that all posts are active</li>
     *   <li>Validates stock availability</li>
     *   <li>Creates a new Purchase with status PENDING</li>
     *   <li>Creates corresponding PurchaseItems</li>
     *   <li>Updates stock</li>
     *   <li>Calculates and sets the total amount</li>
     *   <li>Clears the cart</li>
     * </ul>
     *
     * @return {@link PurchaseDTO} representing the created purchase
     * @throws RuntimeException if the cart is empty,
     *                          if a post is inactive,
     *                          or if there is insufficient stock
     */
    @Transactional
    public PurchaseDTO checkout() {

        User user = getCurrentUser();
        Cart cart = getCartOrThrow(user);

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("El carrito está vacío");
        }

        for (CartItem cartItem : cart.getItems()) {
            Post post = cartItem.getPost();

            if (!post.getActive()) {
                throw new RuntimeException("El post no está activo");
            }

            if (post.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("No hay suficiente stock");
            }
        }

        Purchase purchase = new Purchase();
        purchase.setClient(user);
        purchase.setCreatedAt(LocalDateTime.now());
        purchase.setStatus(PurchaseStatus.PENDING);
        purchase.setTotal(BigDecimal.ZERO);
        purchase.setNumberOrder(UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        purchaseRepository.save(purchase);

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {

            Post post = cartItem.getPost();
            post.setStock(post.getStock() - cartItem.getQuantity());

            PurchaseItem purchaseItem = new PurchaseItem();
            purchaseItem.setPurchase(purchase);
            purchaseItem.setPost(post);
            purchaseItem.setQuantity(cartItem.getQuantity());
            purchaseItem.setPrice(post.getPrice());

            purchaseItemRepository.save(purchaseItem);

            total = total.add(post.getPrice()
                            .multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        purchase.setTotal(total);
        cart.getItems().clear();

        return purchaseMapper.toDTO(purchase);
    }
}