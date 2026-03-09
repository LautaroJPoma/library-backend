package com.lautaro.library.service;

import com.lautaro.library.dto.genre.GenreDTO;
import com.lautaro.library.exception.ResourseNotFoundException;
import com.lautaro.library.mapper.GenreMapper;
import com.lautaro.library.model.Genre;
import com.lautaro.library.repository.GenreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service responsible for managing book genres.
 *
 * <p>Provides CRUD operations for {@link Genre} entities.</p>
 */
@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository repository;
    private final GenreMapper mapper;

    /**
     * Creates a new genre.
     *
     * @param dto genre data
     * @return created {@link GenreDTO}
     * @throws ResourseNotFoundException if a genre with the same name already exists
     */
    @Transactional
    public GenreDTO create(GenreDTO dto) {

        if (repository.existsByName(dto.getName())) {
            throw new ResourseNotFoundException("El genero ya existe");
        }

        Genre genre = mapper.toEntity(dto);

        return mapper.toDTO(repository.save(genre));
    }

    /**
     * Updates an existing genre.
     *
     * @param id genre ID
     * @param dto updated genre data
     * @return updated {@link GenreDTO}
     * @throws ResourseNotFoundException if the genre does not exist
     */
    @Transactional
    public GenreDTO update(Long id, GenreDTO dto) {

        Genre existing = repository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("Genero no encontrado"));

        existing.setName(dto.getName());

        return mapper.toDTO(repository.save(existing));
    }

    /**
     * Retrieves a genre by its ID.
     *
     * @param id genre ID
     * @return {@link GenreDTO}
     * @throws ResourseNotFoundException if the genre does not exist
     */
    public GenreDTO getById(Long id) {

        return mapper.toDTO(repository.findById(id)
                        .orElseThrow(() -> new ResourseNotFoundException("Genero no encontrado")));
    }

    /**
     * Retrieves all genres in a paginated format.
     *
     * @param pageable pagination information
     * @return page of {@link GenreDTO}
     */
    public Page<GenreDTO> getAll(Pageable pageable) {

        return repository.findAll(pageable)
                .map(mapper::toDTO);
    }

    /**
     * Deletes a genre by its ID.
     *
     * @param id genre ID
     * @throws ResourseNotFoundException if the genre does not exist
     */
    @Transactional
    public void delete(Long id) {

        if (!repository.existsById(id)) {
            throw new ResourseNotFoundException("Genero no encontrado");
        }
        repository.deleteById(id);
    }
}
