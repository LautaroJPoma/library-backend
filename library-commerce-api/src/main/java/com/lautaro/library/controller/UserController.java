package com.lautaro.library.controller;

import com.lautaro.library.dto.user.ChangePasswordDTO;
import com.lautaro.library.dto.user.UserCreateUpdateDTO;
import com.lautaro.library.dto.user.UserDTO;
import com.lautaro.library.dto.user.UserProfileUpdateDTO;
import com.lautaro.library.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller responsible for user management.
 *
 * <p>Includes profile operations and administrative user management.</p>
 */
@RestController
@Validated
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }

    @PostMapping
    public ResponseEntity<UserDTO> create(@Valid @RequestBody UserCreateUpdateDTO dto){

        UserDTO user = userService.create(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    /**
     * Updates profile information of the authenticated user.
     *
     * @param dto profile update data
     * @return updated {@link UserDTO}
     */
    @PutMapping("/me")
    public ResponseEntity<UserDTO> updateProfile(@Valid @RequestBody UserProfileUpdateDTO dto) {
        return ResponseEntity.ok(userService.updateCurrentUser(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> update(@Valid @RequestBody UserCreateUpdateDTO dto, @Positive @PathVariable Long id){

        UserDTO user = userService.update(dto, id);

        return ResponseEntity.ok(user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getById(@Positive @PathVariable Long id){

        UserDTO user = userService.getById(id);

        return ResponseEntity.ok(user);
    }

    @GetMapping
    public ResponseEntity<Page<UserDTO>> getAll(Pageable pageable) {
        return ResponseEntity.ok(userService.getAll(pageable));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Positive @PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
