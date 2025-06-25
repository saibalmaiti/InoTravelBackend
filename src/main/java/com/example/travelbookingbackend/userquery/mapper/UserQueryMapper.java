package com.example.travelbookingbackend.userquery.mapper;

import com.example.travelbookingbackend.userquery.dto.CreateUserQueryDTO;

import com.example.travelbookingbackend.userquery.entity.UserQuery;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserQueryMapper {
    UserQuery toEntity(CreateUserQueryDTO createUserQueryDTO);

}
