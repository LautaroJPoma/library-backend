package com.lautaro.library.mapper;

import com.lautaro.library.dto.genre.GenreDTO;
import com.lautaro.library.model.Genre;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GenreMapper {

    GenreDTO toDTO(Genre genre);

    @Mapping(target = "id", ignore = true)
    Genre toEntity(GenreDTO dto);
}
