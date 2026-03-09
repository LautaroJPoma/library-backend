package com.lautaro.library.mapper;

import com.lautaro.library.dto.user.UserCreateUpdateDTO;
import com.lautaro.library.dto.user.UserDTO;
import com.lautaro.library.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO toDto (User user);

    @Mapping(target = "id", ignore = true)
    User toEntity(UserCreateUpdateDTO dto);

}
