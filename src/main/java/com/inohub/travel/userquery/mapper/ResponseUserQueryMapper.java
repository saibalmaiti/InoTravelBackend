package com.inohub.travel.userquery.mapper;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
import com.inohub.travel.userquery.entity.UserQuery;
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
