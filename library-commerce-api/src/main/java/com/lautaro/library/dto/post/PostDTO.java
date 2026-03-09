package com.lautaro.library.dto.post;

import com.lautaro.library.dto.book.BookDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PostDTO {

    private Long id;
    private BookDTO book;
    private BigDecimal price;
    private Integer stock;
    private Boolean active;
}
