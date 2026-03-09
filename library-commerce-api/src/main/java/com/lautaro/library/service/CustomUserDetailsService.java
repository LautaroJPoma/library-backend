package com.lautaro.library.service;

import com.lautaro.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom implementation of {@link UserDetailsService} used by Spring Security.
 *
 * <p>This service loads user-specific data during authentication.
 * It retrieves a user by email and delegates authentication
 * validation to Spring Security.</p>
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Loads a user by email for authentication purposes.
     *
     * <p>This method is invoked automatically by Spring Security
     * during the authentication process.</p>
     *
     * @param email the user's email (used as username)
     * @return {@link UserDetails} representing the authenticated user
     * @throws UsernameNotFoundException if the user does not exist
     */
    @Override
    public UserDetails loadUserByUsername(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
}
