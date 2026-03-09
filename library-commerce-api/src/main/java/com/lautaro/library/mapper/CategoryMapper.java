package com.lautaro.library.mapper;

import com.lautaro.library.dto.category.CategoryDTO;
import com.lautaro.library.model.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryDTO toDTO(Category category);

    @Mapping(target = "id", ignore = true)
    Category toEntity(CategoryDTO dto);
}
