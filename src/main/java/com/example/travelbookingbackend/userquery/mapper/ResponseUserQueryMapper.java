package com.example.travelbookingbackend.userquery.mapper;

import com.example.travelbookingbackend.common.dto.PaginatedResponse;
import com.example.travelbookingbackend.userquery.dto.ResponseUserQueryDTO;
import com.example.travelbookingbackend.userquery.entity.UserQuery;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ResponseUserQueryMapper {
    ResponseUserQueryDTO toResponseUserQueryDTO(UserQuery userQuery);

    List<ResponseUserQueryDTO> toResponseUserQueryDTOList(List<UserQuery> userQueryList);

    default PaginatedResponse<ResponseUserQueryDTO> toPaginatedResponse(Page<UserQuery> userQueryPage) {
        return new PaginatedResponse<>(
                toResponseUserQueryDTOList(userQueryPage.getContent()),
                userQueryPage.getNumber(),
                userQueryPage.getSize(),
                userQueryPage.getTotalElements(),
                userQueryPage.getTotalPages(),
                userQueryPage.isLast()
        );
    }
}
