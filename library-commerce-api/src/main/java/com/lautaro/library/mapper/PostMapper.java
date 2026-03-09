package com.lautaro.library.mapper;

import com.lautaro.library.dto.post.PostCreateUpdateDTO;
import com.lautaro.library.dto.post.PostDTO;
import com.lautaro.library.dto.post.PostSmallDTO;
import com.lautaro.library.model.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {BookMapper.class})
public interface PostMapper {

    PostDTO toDTO(Post post);

    PostSmallDTO toSmallDTO(Post post);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "book", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "featured", ignore = true)
    Post toEntity(PostCreateUpdateDTO dto);
}
