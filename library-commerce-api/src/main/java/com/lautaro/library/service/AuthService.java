package com.lautaro.library.service;

import com.lautaro.library.dto.auth.AuthRequest;
import com.lautaro.library.dto.auth.AuthResponse;
import com.lautaro.library.dto.auth.RegisterRequest;
import com.lautaro.library.exception.BadRequestException;
import com.lautaro.library.model.Cart;
import com.lautaro.library.model.User;
import com.lautaro.library.model.enums.Role;
import com.lautaro.library.repository.CartRepository;
import com.lautaro.library.repository.UserRepository;
import com.lautaro.library.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service responsible for authentication and user registration logic.
 *
 * <p>This service handles:
 * <ul>
 *   <li>User authentication using Spring Security</li>
 *   <li>JWT token generation</li>
 *   <li>User registration with encrypted password</li>
 *   <li>Automatic cart creation for new users</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CartRepository cartRepository;

    /**
     * Authenticates a user using email and password.
     *
     * <p>If authentication is successful, a JWT token is generated
     * and returned to the client.</p>
     *
     * @param request authentication request containing email and password
     * @return {@link AuthResponse} containing the generated JWT token
     * @throws BadRequestException if the user does not exist
     */
    public AuthResponse login(AuthRequest request){

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Usuario no encontrado"));

        String token = jwtService.generateToken(user);

        return new AuthResponse(token);
    }

    /**
     * Registers a new user in the system.
     *
     * <p>This method:
     * <ul>
     *   <li>Validates that the email is not already registered</li>
     *   <li>Encrypts the password</li>
     *   <li>Assigns the default role (ROLE_USER)</li>
     *   <li>Creates an empty cart associated with the user</li>
     *   <li>Generates a JWT token</li>
     * </ul>
     *
     * @param request registration request containing user information
     * @return {@link AuthResponse} containing the generated JWT token
     * @throws BadRequestException if the email is already registered
     */
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("El email ya está registrado");
        }

        User user = new User();
        user.setRole(Role.ROLE_USER);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);

        Cart cart = new Cart();
        cart.setClient(user);
        cart.setCreatedAt(LocalDateTime.now());
        cartRepository.save(cart);

        String token = jwtService.generateToken(user);

        return new AuthResponse(token);
    }
}