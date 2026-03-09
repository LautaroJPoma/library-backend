package com.lautaro.library.service;

import com.lautaro.library.dto.book.BookCreateUpdateDTO;
import com.lautaro.library.dto.book.BookDTO;
import com.lautaro.library.dto.book.BookSmallDTO;
import com.lautaro.library.exception.ResourseNotFoundException;
import com.lautaro.library.mapper.BookMapper;
import com.lautaro.library.model.Book;
import com.lautaro.library.model.Category;
import com.lautaro.library.model.Genre;
import com.lautaro.library.repository.BookRepository;
import com.lautaro.library.repository.CategoryRepository;
import com.lautaro.library.repository.GenreRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * Service responsible for managing books in the system.
 *
 * <p>Handles creation, update, retrieval and deletion of books,
 * including association with Category and Genre.</p>
 */
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final GenreRepository genreRepository;
    private final BookMapper bookMapper;

    /**
     * Creates a new Book entity.
     *
     * <p>The method validates that the provided category and genre exist
     * before persisting the book.</p>
     *
     * @param dto data required to create a new book
     * @return {@link BookDTO} representing the created book
     * @throws ResourseNotFoundException if category or genre does not exist
     */
    @Transactional
    public BookDTO create(BookCreateUpdateDTO dto) {

        Book book = bookMapper.toEntity(dto);

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourseNotFoundException("Categoria no encontrada"));

        Genre genre = genreRepository.findById(dto.getGenreId())
                .orElseThrow(() -> new ResourseNotFoundException("Genero no encontrado"));

        book.setCategory(category);
        book.setGenre(genre);

        return bookMapper.toDTO(bookRepository.save(book));
    }

    /**
     * Updates an existing book.
     *
     * <p>The method updates basic fields and optionally
     * updates category and genre if provided.</p>
     *
     * @param id  the ID of the book to update
     * @param dto updated book data
     * @return {@link BookDTO} representing the updated book
     * @throws ResourseNotFoundException if the book, category or genre does not exist
     */
    @Transactional
    public BookDTO update(Long id, BookCreateUpdateDTO dto) {

        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("Libro no encontrado"));

        existing.setTitle(dto.getTitle());
        existing.setAuthor(dto.getAuthor());
        existing.setDescription(dto.getDescription());
        existing.setImageUrl(dto.getImageUrl());

        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new ResourseNotFoundException("Categoria no encontrada"));
            existing.setCategory(category);
        }

        if (dto.getGenreId() != null) {
            Genre genre = genreRepository.findById(dto.getGenreId())
                    .orElseThrow(() -> new ResourseNotFoundException("Genero no encontrado"));
            existing.setGenre(genre);
        }

        return bookMapper.toDTO(bookRepository.save(existing));
    }

    /**
     * Retrieves a book by its ID.
     *
     * @param id the book identifier
     * @return {@link BookDTO} representing the found book
     * @throws ResourseNotFoundException if the book does not exist
     */
    public BookDTO getById(Long id) {

        return bookMapper.toDTO(bookRepository.findById(id)
                        .orElseThrow(() -> new ResourseNotFoundException("Libro no encontrado")));
    }

    /**
     * Retrieves all books in a paginated format.
     *
     * @param pageable pagination information
     * @return a page of {@link BookSmallDTO}
     */
    public Page<BookSmallDTO> getAll(Pageable pageable) {

        return bookRepository.findAll(pageable)
                .map(bookMapper::toSmallDTO);
    }

    /**
     * Deletes a book by its ID.
     *
     * @param id the book identifier
     * @throws ResourseNotFoundException if the book does not exist
     */
    @Transactional
    public void delete(Long id) {

        if (!bookRepository.existsById(id)) {
            throw new ResourseNotFoundException("Libro no encontrado");
        }
        bookRepository.deleteById(id);
    }
}
