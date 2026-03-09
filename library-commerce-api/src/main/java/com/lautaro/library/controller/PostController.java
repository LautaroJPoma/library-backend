package com.lautaro.library.controller;

import com.lautaro.library.dto.post.PostCreateUpdateDTO;
import com.lautaro.library.dto.post.PostDTO;
import com.lautaro.library.dto.post.PostSmallDTO;
import com.lautaro.library.service.PostService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller responsible for managing posts.
 *
 * <p>Handles creation, updates and activation state of sellable posts.</p>
 */
@RestController
@Validated
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService service;

    /**
     * Creates a new post associated with a book.
     *
     * @param dto post creation data
     * @return created {@link PostDTO}
     */
    @PostMapping
    public ResponseEntity<PostDTO> create(@Valid @RequestBody PostCreateUpdateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostDTO> update(@Positive @PathVariable Long id, @Valid @RequestBody PostCreateUpdateDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDTO> getById(@Positive @PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/filtered")
    public ResponseEntity<Page<PostSmallDTO>> getPosts(
            @RequestParam(required = false) Long category,
            @RequestParam(required = false) Long genre,
            @PageableDefault(size = 12) Pageable pageable
    ) {
        return ResponseEntity.ok(service.getFiltered(category, genre, pageable));
    }

    @GetMapping
    public ResponseEntity<Page<PostSmallDTO>> getAll(@PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(service.getAll(pageable));
    }

    /**
     * Retrieves all featured posts.
     *
     * <p>Returns only posts marked as featured in a paginated format.</p>
     *
     * @param pageable pagination information
     * @return page of featured {@link PostSmallDTO}
     */
    @GetMapping("/featured")
    public ResponseEntity<Page<PostSmallDTO>> getAllFeatured(Pageable pageable) {
        return ResponseEntity.ok(service.getAllFeatured(pageable));
    }

    /**
     * Soft-deactivates a post.
     *
     * <p>The post remains stored but becomes unavailable for purchase.</p>
     *
     * @param id post ID
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@Positive @PathVariable Long id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
