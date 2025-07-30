package com.inohub.travel.userquery.controller;

import com.inohub.travel.common.enums.QueryType;
import com.inohub.travel.userquery.dto.CreateUserQueryDTO;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
import com.inohub.travel.userquery.service.UserQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "User Queries", description = "APIs for creating and managing user queries and support requests")
public class PublicUserQueryController {
    private final UserQueryService userQueryService;

    @PostMapping("/create-query")
    @Operation(
            summary = "Create a new user query",
            description = "Creates a new user query or support request. Email or phone contact information is required."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Query created successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseUserQueryDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data or missing contact information",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "A open query exists for the mentioned contact",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<ResponseUserQueryDTO> createQuery(
            @Parameter(
                    description = "User query data",
                    required = true
            )
            @Valid @RequestBody CreateUserQueryDTO createUserQueryDTO
    ) {
        if (createUserQueryDTO.getContact() == null || createUserQueryDTO.getContact().isBlank())
            throw new IllegalArgumentException("Email or Phone should be not blank");
        return ResponseEntity.status(HttpStatus.CREATED).body(userQueryService.createQuery(createUserQueryDTO, null, QueryType.GENERIC));
    }
    //todo: query status using query number

}
