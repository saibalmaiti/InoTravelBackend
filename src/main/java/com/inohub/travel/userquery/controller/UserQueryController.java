package com.inohub.travel.userquery.controller;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.enums.QueryStatus;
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
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Private User Queries", description = "APIs for authenticated users to create and manage their support queries")
public class UserQueryController {

    private final UserQueryService userQueryService;

    @PostMapping("/create-query")
    @Operation(
        summary = "Create a new user query",
        description = "Creates a new support query for the authenticated user"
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
            description = "Invalid query data or validation failed",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized access",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error",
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
        String tokenUid = getTokenUid();
        return ResponseEntity.status(HttpStatus.CREATED).body(userQueryService.createQuery(createUserQueryDTO, tokenUid, QueryType.GENERIC));
    }

    @GetMapping("/get-queries-for-user")
    @Operation(
        summary = "Get user queries",
        description = "Retrieves paginated list of all queries for the authenticated user with optional status filter"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "User queries retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = PaginatedResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized access",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = @Content(schema = @Schema(hidden = true))
        )
    })
    public ResponseEntity<PaginatedResponse<ResponseUserQueryDTO>> getUserQueries(
        @Parameter(
            description = "Filter by query status"
        )
        @RequestParam(required = false) QueryStatus status,
        @Parameter(
            description = "Page number (0-based)"
        )
        @RequestParam(defaultValue = "0") int page,
        @Parameter(
            description = "Number of results per page"
        )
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
