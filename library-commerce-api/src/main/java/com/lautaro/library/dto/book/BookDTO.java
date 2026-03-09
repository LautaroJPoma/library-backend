package com.lautaro.library.dto.book;

import com.lautaro.library.dto.category.CategoryDTO;
import com.lautaro.library.dto.genre.GenreDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BookDTO {

    private Long id;
    private String title;
    private String author;
    private String description;
    private String imageUrl;
    private CategoryDTO category;
    private GenreDTO genre;

}
