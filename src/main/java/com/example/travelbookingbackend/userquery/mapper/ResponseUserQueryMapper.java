package com.example.travelbookingbackend.userquery.mapper;

import com.example.travelbookingbackend.common.dto.PaginatedResponse;
import com.example.travelbookingbackend.userquery.dto.CreateUserQueryDTO;
import com.example.travelbookingbackend.userquery.dto.ResponseUserQueryDTO;
import com.example.travelbookingbackend.userquery.entity.UserQuery;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ResponseUserQueryMapper {
    ResponseUserQueryDTO toCreateUserQueryDTO(UserQuery userQuery);

    List<ResponseUserQueryDTO> toCreateUserQueryDTOList(List<UserQuery> userQueryList);

    default PaginatedResponse<ResponseUserQueryDTO> toPaginatedResponse(Page<UserQuery> userQueryPage) {
        return new PaginatedResponse<>(
                toCreateUserQueryDTOList(userQueryPage.getContent()),
                userQueryPage.getNumber(),
                userQueryPage.getSize(),
                userQueryPage.getTotalElements(),
                userQueryPage.getTotalPages(),
                userQueryPage.isLast()
        );
    }
}
