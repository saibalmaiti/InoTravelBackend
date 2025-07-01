package com.example.travelbookingbackend.userquery.controller;

import com.example.travelbookingbackend.common.enums.QueryType;
import com.example.travelbookingbackend.userquery.dto.CreateUserQueryDTO;
import com.example.travelbookingbackend.userquery.dto.ResponseUserQueryDTO;
import com.example.travelbookingbackend.userquery.service.UserQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/public")
@RequiredArgsConstructor
public class PublicUserQueryController {
    private final UserQueryService userQueryService;

    @PostMapping("/create-query")
    public ResponseEntity<ResponseUserQueryDTO> createQuery(@Valid @RequestBody CreateUserQueryDTO createUserQueryDTO) {
        if (createUserQueryDTO.getContact()== null || createUserQueryDTO.getContact().isBlank())
            throw new IllegalArgumentException("Email or Phone should be not blank");
        return ResponseEntity.status(HttpStatus.CREATED).body(userQueryService.createQuery(createUserQueryDTO, null, QueryType.GENERIC));
    }
    //todo: query status using query number

}
