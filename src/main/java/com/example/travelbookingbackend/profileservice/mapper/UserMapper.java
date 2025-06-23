package com.example.travelbookingbackend.profileservice.mapper;

import com.example.travelbookingbackend.profileservice.dto.UserDTO;
import com.example.travelbookingbackend.profileservice.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "createdAt", expression = "java(new java.util.Date())")
    @Mapping(target = "updatedAt", expression = "java(new java.util.Date())")
    User toEntity(UserDTO dto);

    UserDTO toDto(User user);
}
