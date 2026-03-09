package com.lautaro.library.service;

import com.lautaro.library.dto.user.ChangePasswordDTO;
import com.lautaro.library.dto.user.UserCreateUpdateDTO;
import com.lautaro.library.dto.user.UserDTO;
import com.lautaro.library.dto.user.UserProfileUpdateDTO;
import com.lautaro.library.exception.BadRequestException;
import com.lautaro.library.exception.ResourseNotFoundException;
import com.lautaro.library.mapper.UserMapper;
import com.lautaro.library.model.User;
import com.lautaro.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service responsible for managing user operations.
 *
 * <p>Handles user retrieval, profile updates, password changes,
 * and administrative user management.</p>
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Retrieves the currently authenticated user's profile.
     *
     * @return {@link UserDTO} representing the authenticated user
     */
    public UserDTO getCurrentUser() {

        User user = (User) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return userMapper.toDto(user);
    }

    /**
     * Creates a new user.
     *
     * <p>Password is encrypted before persistence.</p>
     *
     * @param dto user data
     * @return created {@link UserDTO}
     */
    public UserDTO create(UserCreateUpdateDTO dto) {

        User user = userMapper.toEntity(dto);

        user.setFirstName(dto.getFirstName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setLastName(dto.getLastName());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        return userMapper.toDto(userRepository.save(user));
    }

    /**
     * Updates a user by ID.
     *
     * @param dto updated user data
     * @param id user ID
     * @return updated {@link UserDTO}
     * @throws ResourseNotFoundException if the user does not exist
     */
    public UserDTO update(UserCreateUpdateDTO dto, Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResourseNotFoundException("Usuario no encontrado"));

        user.setFirstName(dto.getFirstName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setLastName(dto.getLastName());

        return userMapper.toDto(userRepository.save(user));
    }

    /**
     * Updates profile information of the authenticated user.
     *
     * @param dto profile update data
     * @return updated {@link UserDTO}
     */
    public UserDTO updateCurrentUser(UserProfileUpdateDTO dto){

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourseNotFoundException("Usuario no encontrado"));

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhone(dto.getPhone());

        return userMapper.toDto(userRepository.save(user));
    }

    /**
     * Retrieves a user by ID.
     *
     * @param id user ID
     * @return {@link UserDTO}
     * @throws ResourseNotFoundException if the user does not exist
     */
    public UserDTO getById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResourseNotFoundException("Usuario no encontrado"));

        return userMapper.toDto(user);
    }

    /**
     * Retrieves all users in a paginated format.
     *
     * @param pageable pagination information
     * @return page of {@link UserDTO}
     */
    public Page<UserDTO> getAll(Pageable pageable) {

        return userRepository.findAll(pageable)
                .map(userMapper::toDto);
    }

    /**
     * Deletes a user by ID.
     *
     * @param id user ID
     * @throws ResourseNotFoundException if the user does not exist
     */
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourseNotFoundException("Libro no encontrado");
        }
        userRepository.deleteById(id);
    }

}
