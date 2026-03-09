package com.lautaro.library.service;

import com.lautaro.library.dto.post.PostCreateUpdateDTO;
import com.lautaro.library.dto.post.PostDTO;
import com.lautaro.library.dto.post.PostSmallDTO;
import com.lautaro.library.exception.ResourseNotFoundException;
import com.lautaro.library.mapper.PostMapper;
import com.lautaro.library.model.Book;
import com.lautaro.library.model.Post;
import com.lautaro.library.repository.BookRepository;
import com.lautaro.library.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service responsible for managing product posts.
 *
 * <p>A Post represents a sellable item linked to a Book.
 * This service handles creation, update, retrieval and soft deactivation
 * of posts, as well as featured filtering.</p>
 */
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository repository;
    private final BookRepository bookRepository;
    private final PostMapper mapper;

    /**
     * Creates a new Post associated with a Book.
     *
     * <p>The post is created as active by default and may optionally
     * be marked as featured.</p>
     *
     * @param dto data required to create the post
     * @return {@link PostDTO} representing the created post
     * @throws ResourseNotFoundException if the associated book does not exist
     */
    @Transactional
    public PostDTO create(PostCreateUpdateDTO dto) {

        Book book = bookRepository.findById(dto.getBookId())
                .orElseThrow(() -> new ResourseNotFoundException("Post no encontrado"));

        Post post = mapper.toEntity(dto);
        post.setBook(book);
        post.setActive(true);
        post.setFeatured(dto.getFeatured());

        return mapper.toDTO(repository.save(post));
    }

    /**
     * Updates an existing Post.
     *
     * <p>Allows updating price, stock, featured status and optionally
     * reassigning the associated book.</p>
     *
     * @param id  post ID
     * @param dto updated post data
     * @return updated {@link PostDTO}
     * @throws ResourseNotFoundException if the post or book does not exist
     */
    @Transactional
    public PostDTO update(Long id, PostCreateUpdateDTO dto) {

        Post existing = repository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("Post no encontrado"));

        existing.setPrice(dto.getPrice());
        existing.setStock(dto.getStock());
        existing.setFeatured(dto.getFeatured());

        if (dto.getBookId() != null) {
            Book book = bookRepository.findById(dto.getBookId())
                    .orElseThrow(() -> new ResourseNotFoundException("Libro no encontrado"));
            existing.setBook(book);
        }

        return mapper.toDTO(repository.save(existing));
    }

    /**
     * Retrieves a post by its ID.
     *
     * @param id post ID
     * @return {@link PostDTO}
     * @throws ResourseNotFoundException if the post does not exist
     */
    public PostDTO getById(Long id) {

        return mapper.toDTO(repository.findById(id)
                        .orElseThrow(() -> new ResourseNotFoundException("Post no encontrado")));
    }

    public Page<PostSmallDTO> getAll(Pageable pageable) {

        return repository.findAll(pageable)
                .map(mapper::toSmallDTO);
    }

    /**
     * Retrieves all active posts in a paginated format.
     *
     * @param pageable pagination information
     * @return page of {@link PostSmallDTO}
     */
    public Page<PostSmallDTO> getFiltered(Long categoryId, Long genreId, Pageable pageable) {

        return repository.findFiltered(categoryId, genreId, pageable)
                .map(mapper::toSmallDTO);
    }

    /**
     * Retrieves all featured posts in a paginated format.
     *
     * @param pageable pagination information
     * @return page of featured {@link PostSmallDTO}
     */
    public Page<PostSmallDTO> getAllFeatured(Pageable pageable) {
        return repository.findByActiveTrueAndFeaturedTrue(pageable)
                .map(mapper::toSmallDTO);
    }

    /**
     * Soft-deactivates a post.
     *
     * <p>The post remains in the database but becomes unavailable
     * for purchase operations.</p>
     *
     * @param id post ID
     * @throws ResourseNotFoundException if the post does not exist
     */
    @Transactional
    public void deactivate(Long id) {

        Post post = repository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("Post no encontrado"));

        post.setActive(false);
    }
}
