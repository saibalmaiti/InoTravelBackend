package com.example.travelbookingbackend.profileservice.mapper;

import com.example.travelbookingbackend.profileservice.dto.UserDTO;
import com.example.travelbookingbackend.profileservice.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(UserDTO dto);

    UserDTO toDto(User user);
}
