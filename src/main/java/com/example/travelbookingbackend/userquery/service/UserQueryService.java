package com.example.travelbookingbackend.userquery.service;

import com.example.travelbookingbackend.common.enums.QueryStatus;
import com.example.travelbookingbackend.common.enums.QueryType;
import com.example.travelbookingbackend.common.exception.UserDoesnotExistsException;
import com.example.travelbookingbackend.profileservice.entity.User;
import com.example.travelbookingbackend.profileservice.repository.UserRepo;
import com.example.travelbookingbackend.userquery.dto.CreateUserQueryDTO;
import com.example.travelbookingbackend.userquery.dto.ResponseUserQueryDTO;
import com.example.travelbookingbackend.userquery.entity.UserQuery;
import com.example.travelbookingbackend.userquery.exception.DuplicateOpenQueryException;
import com.example.travelbookingbackend.userquery.mapper.UserQueryMapper;
import com.example.travelbookingbackend.userquery.repository.UserQueryRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserQueryService {
    private static final String emailRegex = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$";
    private static final String phoneRegex = "^[0-9]{10}$";

    private final UserQueryRepo userQueryRepo;
    private final UserQueryMapper userQueryMapper;
    private final UserRepo userRepo;

    public ResponseEntity<String> createQuery(CreateUserQueryDTO createUserQueryDTO, String requestUid, QueryType queryType) {
        UserQuery userQuery = userQueryMapper.toEntity(createUserQueryDTO);
        //auth user query
        if(requestUid != null) {
            User user = userRepo.findById(requestUid)
                    .orElseThrow(() -> new UserDoesnotExistsException("User not found"));
            userQuery.setUser(user);
        } else {
            if(createUserQueryDTO.getContact().matches(emailRegex))
                userQuery.setEmail(createUserQueryDTO.getContact());
            else if(createUserQueryDTO.getContact().matches(phoneRegex))
                userQuery.setPhone(createUserQueryDTO.getContact());
            else
                throw new IllegalArgumentException("Email or Phone should be valid");
            //check if existing query present in OPEN state with same phone/email
            Optional<UserQuery> existingQuery;
            if(userQuery.getPhone() != null)
                existingQuery = userQueryRepo.findByPhoneAndStatus(userQuery.getPhone(), QueryStatus.OPEN);
            else
                existingQuery = userQueryRepo.findByEmailAndStatus(userQuery.getEmail(), QueryStatus.OPEN);
            if(existingQuery.isPresent())
                throw new DuplicateOpenQueryException("An open query already exists for this phone/email with query id " + existingQuery.get().getId());
        }

        //set query type
        userQuery.setStatus(QueryStatus.OPEN);
        userQuery.setQueryType(queryType);
        UserQuery savedUserQuery = userQueryRepo.save(userQuery);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUserQuery.getId().toString());
    }

    public Page<ResponseUserQueryDTO> getUserQueries(String uid, int page, int size) {
        return null;
    }
}
