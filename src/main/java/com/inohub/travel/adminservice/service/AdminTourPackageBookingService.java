package com.inohub.travel.adminservice.service;

import com.inohub.travel.common.enums.QueryStatus;
import com.inohub.travel.common.enums.QueryType;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
import com.inohub.travel.userquery.entity.UserQuery;
import com.inohub.travel.userquery.mapper.ResponseUserQueryMapper;
import com.inohub.travel.userquery.repository.UserQueryRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminTourPackageBookingService {
    private final UserQueryRepo userQueryRepo;
    private final ResponseUserQueryMapper responseUserQueryMapper;

    public long countAwaitingNewBookings() {
        return userQueryRepo.countUserQueriesByQueryTypeAndStatus(QueryType.PACKAGE, QueryStatus.OPEN);
    }

    public List<ResponseUserQueryDTO> getAwaitingNewBookings() {
        List<UserQuery> userQueries = userQueryRepo.findAllByQueryTypeAndStatus(QueryType.PACKAGE, QueryStatus.OPEN);
        if (!userQueries.isEmpty()) {
            return userQueries.stream().map(userQuery -> {
                ResponseUserQueryDTO responseUserQueryDTO = responseUserQueryMapper.toResponseUserQueryDTO(userQuery);
                responseUserQueryDTO.setMessage(responseUserQueryDTO.getMessage().replace("---ADMIN_META---", ""));
                return responseUserQueryDTO;
            }).toList();
        }
        return List.of();
    }

    public void changeTourPackageStatus(String ticketId, QueryStatus queryStatus) {
        UserQuery userQuery = userQueryRepo.findByTicketId(ticketId).orElseThrow(() -> new IllegalArgumentException("Tour booking id doesn't exists"));
        if (validateStatusChange(userQuery.getStatus(), queryStatus))
            userQuery.setStatus(queryStatus);
        else throw new IllegalArgumentException("Tour booking status change is not valid");
        userQueryRepo.save(userQuery);
    }

    private Boolean validateStatusChange(QueryStatus currentStatus, QueryStatus newStatus) {
        if (currentStatus == QueryStatus.OPEN) {
            return newStatus == QueryStatus.IN_PROGRESS;
        } else if (currentStatus == QueryStatus.IN_PROGRESS)
            return newStatus == QueryStatus.CLOSED || newStatus == QueryStatus.RESOLVED;
        else if (currentStatus == QueryStatus.RESOLVED)
            return newStatus == QueryStatus.CLOSED;
        else if (currentStatus == QueryStatus.CLOSED)
            return newStatus == QueryStatus.IN_PROGRESS;
        return false;
    }

    public List<ResponseUserQueryDTO> getBookings(QueryStatus queryStatus) {
        List<UserQuery> userQueries = userQueryRepo.findAllByQueryTypeAndStatus(QueryType.PACKAGE, queryStatus);
        if (!userQueries.isEmpty()) {
            return userQueries.stream().map(userQuery -> {
                ResponseUserQueryDTO responseUserQueryDTO = responseUserQueryMapper.toResponseUserQueryDTO(userQuery);
                responseUserQueryDTO.setMessage(responseUserQueryDTO.getMessage().replace("---ADMIN_META---", ""));
                return responseUserQueryDTO;
            }).toList();
        }
        return List.of();
    }
}
