package com.inohub.travel.userquery.controller;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.enums.QueryStatus;
import com.inohub.travel.common.enums.QueryType;
import com.inohub.travel.userquery.dto.CreateUserQueryDTO;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
import com.inohub.travel.userquery.service.UserQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/private")
public class UserQueryController {

    private final UserQueryService userQueryService;

    @PostMapping("/create-query")
    public ResponseEntity<ResponseUserQueryDTO> createQuery(@Valid @RequestBody CreateUserQueryDTO createUserQueryDTO) {
        String tokenUid = getTokenUid();
        return ResponseEntity.status(HttpStatus.CREATED).body(userQueryService.createQuery(createUserQueryDTO, tokenUid, QueryType.GENERIC));
    }

    @GetMapping("/get-queries-for-user")
    public ResponseEntity<PaginatedResponse<ResponseUserQueryDTO>> getUserQueries(
            @RequestParam(required = false)QueryStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        String uid = getTokenUid();
        PaginatedResponse<ResponseUserQueryDTO> queries = userQueryService.getUserQueries(uid, page, size, status);
        return ResponseEntity.ok(queries);
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
