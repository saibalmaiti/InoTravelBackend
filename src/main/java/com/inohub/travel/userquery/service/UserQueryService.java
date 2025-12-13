package com.inohub.travel.userquery.service;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.enums.NotificationEventType;
import com.inohub.travel.common.enums.QueryStatus;
import com.inohub.travel.common.enums.QueryType;
import com.inohub.travel.common.exception.UserDoesnotExistsException;
import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.pubsub.NotificationPublisher;
import com.inohub.travel.profileservice.entity.User;
import com.inohub.travel.profileservice.repository.UserRepo;
import com.inohub.travel.userquery.dto.CreateUserQueryDTO;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
import com.inohub.travel.userquery.entity.UserQuery;
import com.inohub.travel.userquery.exception.DuplicateOpenQueryException;
import com.inohub.travel.userquery.mapper.ResponseUserQueryMapper;
import com.inohub.travel.userquery.mapper.UserQueryMapper;
import com.inohub.travel.userquery.repository.UserQueryRepo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserQueryService {
    private static final String emailRegex = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$";
    private static final String phoneRegex = "^[0-9]{10}$";

    private final UserQueryRepo userQueryRepo;
    private final UserRepo userRepo;
    private final UserQueryMapper userQueryMapper;
    private final ResponseUserQueryMapper responseUserQueryMapper;

    private final NotificationPublisher notificationPublisher;
    private final ObjectMapper mapper;


    public ResponseUserQueryDTO createQuery(CreateUserQueryDTO createUserQueryDTO, String requestUid, QueryType queryType) {
        UserQuery userQuery = userQueryMapper.toEntity(createUserQueryDTO);
        //auth user query
        if (requestUid != null) {
            User user = userRepo.findById(requestUid)
                    .orElseThrow(() -> new UserDoesnotExistsException("User not found"));
            userQuery.setUser(user);
        } else {
            if (createUserQueryDTO.getContact().matches(emailRegex))
                userQuery.setEmail(createUserQueryDTO.getContact());
            else if (createUserQueryDTO.getContact().matches(phoneRegex))
                userQuery.setPhone(createUserQueryDTO.getContact());
            else
                throw new IllegalArgumentException("Email or Phone should be valid");
            //check if existing query present in OPEN state with same phone/email
//            Optional<UserQuery> existingQuery;
//            if (userQuery.getPhone() != null)
//                existingQuery = userQueryRepo.findByPhoneAndStatus(userQuery.getPhone(), QueryStatus.OPEN);
//            else
//                existingQuery = userQueryRepo.findByEmailAndStatus(userQuery.getEmail(), QueryStatus.OPEN);
//            if (existingQuery.isPresent())
//                throw new DuplicateOpenQueryException("An open query already exists for this phone/email with query id " + existingQuery.get().getTicketId());
        }

        //set query type
        userQuery.setStatus(QueryStatus.OPEN);
        userQuery.setQueryType(queryType);
        userQuery.setTicketId(generateTicketId(queryType));
        try {
            UserQuery savedUserQuery = userQueryRepo.save(userQuery);
            if(savedUserQuery.getMessage().contains("---ADMIN_META---"))
                savedUserQuery.setMessage(savedUserQuery.getMessage().split("---ADMIN_META---")[0]);
            ResponseUserQueryDTO responseUserQueryDTO = responseUserQueryMapper.toResponseUserQueryDTO(savedUserQuery);
            //creating notification event
            publishQueryNotification(userQuery, responseUserQueryDTO);
            return responseUserQueryDTO;
        } catch (Exception e) {
            log.error("Error creating user query {}", e.getMessage());
            throw new RuntimeException("Error creating user query " + e.getMessage());
        }
    }

    //todo: email and mobile number getting issue:solved
    private void publishQueryNotification(UserQuery userQuery, ResponseUserQueryDTO responseUserQueryDTO) {
        NotificationDTO notificationDTO = new NotificationDTO();
        notificationDTO.setReceiverName(userQuery.getName() != null ? userQuery.getName() : userQuery.getUser().getName());
        notificationDTO.setEmail(userQuery.getEmail() != null ? userQuery.getEmail() : (userQuery.getUser() != null ? userQuery.getUser().getEmail() : null));
        notificationDTO.setMobileNumber(userQuery.getPhone() != null ? userQuery.getPhone() : (userQuery.getUser() != null ? userQuery.getUser().getPhoneNumber() : null));
        Map<String, Object> payloadMap = mapper.convertValue(responseUserQueryDTO, new TypeReference<>() {
        });
        notificationDTO.setPayload(payloadMap);
        notificationDTO.setNotificationEventType(NotificationEventType.USER_QUERY_CREATED);
        notificationPublisher.publishNotification(notificationDTO);
    }

    public PaginatedResponse<ResponseUserQueryDTO> getUserQueries(String uid, int page, int size, QueryStatus queryStatus) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<UserQuery> queryPage;
        if (queryStatus == null)
            queryPage = userQueryRepo.findByUser_UidAndQueryType(uid, QueryType.GENERIC, pageable);
        else
            queryPage = userQueryRepo.findByUser_UidAndStatusAndQueryType(uid, queryStatus, QueryType.GENERIC, pageable);
        return responseUserQueryMapper.toPaginatedResponse(queryPage);
    }

    private String generateTicketId(QueryType queryType) {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE); // yyyyMMdd
        String randomPart = RandomStringUtils.randomAlphanumeric(6).toUpperCase();
        if (queryType == QueryType.PACKAGE)
            return "TPB-" + date + "-" + randomPart;
        return "TCK-" + date + "-" + randomPart;
    }
}
