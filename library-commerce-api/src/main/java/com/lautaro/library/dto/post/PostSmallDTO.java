package com.lautaro.library.dto.post;

import com.lautaro.library.dto.book.BookSmallDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PostSmallDTO {

    private Long id;
    private BookSmallDTO book;
    private BigDecimal price;
    private Boolean active;

}
