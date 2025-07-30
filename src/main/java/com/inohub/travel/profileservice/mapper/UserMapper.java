package com.inohub.travel.profileservice.mapper;

import com.inohub.travel.profileservice.dto.UserDTO;
import com.inohub.travel.profileservice.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(UserDTO dto);

    UserDTO toDto(User user);
}
