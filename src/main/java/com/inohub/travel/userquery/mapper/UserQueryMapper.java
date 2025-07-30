package com.inohub.travel.userquery.mapper;

import com.inohub.travel.userquery.dto.CreateUserQueryDTO;

import com.inohub.travel.userquery.entity.UserQuery;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserQueryMapper {
    UserQuery toEntity(CreateUserQueryDTO createUserQueryDTO);

}
