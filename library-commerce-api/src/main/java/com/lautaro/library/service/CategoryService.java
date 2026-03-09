package com.lautaro.library.service;

import com.lautaro.library.dto.category.CategoryDTO;
import com.lautaro.library.exception.ResourseNotFoundException;
import com.lautaro.library.mapper.CategoryMapper;
import com.lautaro.library.model.Category;
import com.lautaro.library.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service responsible for managing book categories.
 *
 * <p>Provides CRUD operations for {@link Category} entities.</p>
 */
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository repository;
    private final CategoryMapper mapper;

    /**
     * Creates a new category.
     *
     * @param dto category data
     * @return created {@link CategoryDTO}
     * @throws ResourseNotFoundException if a category with the same name already exists
     */
    @Transactional
    public CategoryDTO create(CategoryDTO dto) {

        if (repository.existsByName(dto.getName())) {
            throw new ResourseNotFoundException("La categoria ya existe");
        }

        Category category = mapper.toEntity(dto);

        return mapper.toDTO(repository.save(category));
    }

    /**
     * Updates an existing category.
     *
     * @param id category ID
     * @param dto updated category data
     * @return updated {@link CategoryDTO}
     * @throws ResourseNotFoundException if the category does not exist
     */
    @Transactional
    public CategoryDTO update(Long id, CategoryDTO dto) {

        Category existing = repository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("Categoria no encontrada"));

        existing.setName(dto.getName());

        return mapper.toDTO(repository.save(existing));
    }

    /**
     * Retrieves a category by its ID.
     *
     * @param id category ID
     * @return {@link CategoryDTO}
     * @throws ResourseNotFoundException if the category does not exist
     */
    public CategoryDTO getById(Long id) {

        return mapper.toDTO(repository.findById(id)
                        .orElseThrow(() -> new ResourseNotFoundException("Categoria no encontrada")));
    }

    /**
     * Retrieves all categories in a paginated format.
     *
     * @param pageable pagination information
     * @return page of {@link CategoryDTO}
     */
    public Page<CategoryDTO> getAll(Pageable pageable) {

        return repository.findAll(pageable)
                .map(mapper::toDTO);
    }

    /**
     * Deletes a category by its ID.
     *
     * @param id category ID
     * @throws ResourseNotFoundException if the category does not exist
     */
    @Transactional
    public void delete(Long id) {

        if (!repository.existsById(id)) {
            throw new ResourseNotFoundException("Categoria no encontrada");
        }
        repository.deleteById(id);
    }
}
