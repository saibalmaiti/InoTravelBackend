package com.inohub.travel.userquery.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserQueryServiceTest {

    @Mock private UserQueryRepo userQueryRepo;
    @Mock private UserRepo userRepo;
    @Mock private UserQueryMapper userQueryMapper;
    @Mock private ResponseUserQueryMapper responseUserQueryMapper;
    @Mock private NotificationPublisher notificationPublisher;
    @Mock private ObjectMapper mapper;

    @InjectMocks private UserQueryService userQueryService;

    private User testUser;
    private UserQuery testUserQuery;
    private CreateUserQueryDTO createUserQueryDTO;
    private ResponseUserQueryDTO responseUserQueryDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUid("test-uid");
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPhoneNumber("1234567890");

        testUserQuery = new UserQuery();
        testUserQuery.setId(1L);
        testUserQuery.setTicketId("TICKET123");
        testUserQuery.setName("Test User");
        testUserQuery.setEmail("test@example.com");
        testUserQuery.setPhone("1234567890");
        testUserQuery.setSubject("Test Subject");
        testUserQuery.setMessage("Test Message");
        testUserQuery.setStatus(QueryStatus.OPEN);
        testUserQuery.setQueryType(QueryType.GENERIC);
        testUserQuery.setUser(testUser);

        createUserQueryDTO = new CreateUserQueryDTO();
        createUserQueryDTO.setName("Test User");
        createUserQueryDTO.setContact("test@example.com");
        createUserQueryDTO.setSubject("Test Subject");
        createUserQueryDTO.setMessage("Test Message");

        responseUserQueryDTO = new ResponseUserQueryDTO();
        responseUserQueryDTO.setTicketId("TICKET123");
        responseUserQueryDTO.setSubject("Test Subject");
        responseUserQueryDTO.setMessage("Test Message");
        responseUserQueryDTO.setStatus(QueryStatus.OPEN);
        responseUserQueryDTO.setQueryType(QueryType.GENERIC);
    }

    @Test
    void createQuery_WithAuthenticatedUser_Success() {
        when(userRepo.findById("test-uid")).thenReturn(Optional.of(testUser));
        when(userQueryMapper.toEntity(createUserQueryDTO)).thenReturn(testUserQuery);
        when(userQueryRepo.save(any())).thenReturn(testUserQuery);
        when(responseUserQueryMapper.toResponseUserQueryDTO(testUserQuery)).thenReturn(responseUserQueryDTO);
        when(mapper.convertValue(any(), any(TypeReference.class)))
                .thenReturn(Map.of("ticketId", "TICKET123"));

        ResponseUserQueryDTO result = userQueryService.createQuery(createUserQueryDTO, "test-uid", QueryType.GENERIC);

        assertNotNull(result);
        assertEquals("TICKET123", result.getTicketId());

        ArgumentCaptor<NotificationDTO> notificationCaptor = ArgumentCaptor.forClass(NotificationDTO.class);
        verify(notificationPublisher).publishNotification(notificationCaptor.capture());
        NotificationDTO captured = notificationCaptor.getValue();
        assertEquals("Test User", captured.getReceiverName());
        assertEquals("test@example.com", captured.getEmail());
        assertEquals("1234567890", captured.getMobileNumber());
    }

    @Test
    void createQuery_Unauthenticated_Email_Success() {
        createUserQueryDTO.setContact("user@email.com");
        testUserQuery.setEmail("user@email.com");
        testUserQuery.setUser(null);

        when(userQueryMapper.toEntity(createUserQueryDTO)).thenReturn(testUserQuery);
        when(userQueryRepo.save(any())).thenReturn(testUserQuery);
        when(responseUserQueryMapper.toResponseUserQueryDTO(testUserQuery)).thenReturn(responseUserQueryDTO);
        when(mapper.convertValue(any(), any(TypeReference.class)))
                .thenReturn(Map.of("ticketId", "TICKET123"));

        ResponseUserQueryDTO result = userQueryService.createQuery(createUserQueryDTO, null, QueryType.GENERIC);
        assertNotNull(result);
        assertEquals("TICKET123", result.getTicketId());
    }

    @Test
    void createQuery_DuplicatePhone_ThrowsException() {
        createUserQueryDTO.setContact("9876543210");
        testUserQuery.setPhone("9876543210");
        testUserQuery.setUser(null);

        when(userQueryMapper.toEntity(createUserQueryDTO)).thenReturn(testUserQuery);
        when(userQueryRepo.findByPhoneAndStatus("9876543210", QueryStatus.OPEN))
                .thenReturn(Optional.of(new UserQuery()));

        assertThrows(DuplicateOpenQueryException.class, () ->
                userQueryService.createQuery(createUserQueryDTO, null, QueryType.GENERIC));
    }

    @Test
    void createQuery_InvalidContact_ThrowsException() {
        createUserQueryDTO.setContact("invalid-contact");

        assertThrows(IllegalArgumentException.class, () ->
                userQueryService.createQuery(createUserQueryDTO, null, QueryType.GENERIC));
    }

    @Test
    void getUserQueries_WithStatus_Success() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        Page<UserQuery> page = new PageImpl<>(List.of(testUserQuery));
        PaginatedResponse<ResponseUserQueryDTO> expectedResponse = new PaginatedResponse<>();

        when(userQueryRepo.findByUser_UidAndStatus("test-uid", QueryStatus.OPEN, pageable)).thenReturn(page);
        when(responseUserQueryMapper.toPaginatedResponse(page)).thenReturn(expectedResponse);

        PaginatedResponse<ResponseUserQueryDTO> result = userQueryService.getUserQueries("test-uid", 0, 10, QueryStatus.OPEN);
        assertEquals(expectedResponse, result);
    }

    @Test
    void getUserQueries_WithoutStatus_Success() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        Page<UserQuery> page = new PageImpl<>(List.of(testUserQuery));
        PaginatedResponse<ResponseUserQueryDTO> expectedResponse = new PaginatedResponse<>();

        when(userQueryRepo.findByUser_Uid("test-uid", pageable)).thenReturn(page);
        when(responseUserQueryMapper.toPaginatedResponse(page)).thenReturn(expectedResponse);

        PaginatedResponse<ResponseUserQueryDTO> result = userQueryService.getUserQueries("test-uid", 0, 10, null);
        assertEquals(expectedResponse, result);
    }
}
