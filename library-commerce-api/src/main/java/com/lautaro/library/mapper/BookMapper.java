package com.lautaro.library.mapper;

import com.lautaro.library.dto.book.*;
import com.lautaro.library.model.Book;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class, GenreMapper.class})
public interface BookMapper {

    BookDTO toDTO(Book book);

    BookSmallDTO toSmallDTO(Book book);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "genre", ignore = true)
    Book toEntity(BookCreateUpdateDTO dto);
}
