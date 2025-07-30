package com.inohub.travel.profileservice.controller;

import com.inohub.travel.profileservice.dto.UserDTO;
import com.inohub.travel.common.exception.UnAuthorizedAccessException;
import com.inohub.travel.profileservice.dto.UserUpdateDTO;
import com.inohub.travel.profileservice.service.UserService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/v1/private")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User Management", description = "APIs for user profile management and registration")
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    @Operation(
        summary = "Register a new user",
        description = "Creates a new user account with the provided information. After creating the user, the client should call getIdToken(true) to refresh the token and get token with claim."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "User registered successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UserDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data or validation failed",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Token UID and request UID do not match",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "409",
            description = "User already exists",
            content = @Content(schema = @Schema(hidden = true))
        )
    })
    public ResponseEntity<UserDTO> createUser(
        @Parameter(
            description = "User registration data",
            required = true
        )
        @Valid @RequestBody UserDTO userDTO
    ) {
        if(validateTokenWithRequest(userDTO.getUid()))
            throw new UnAuthorizedAccessException("Token uid and request uid do not match");
    return userService.createUser(userDTO);
    //note:after creating the user client should do getIdToken(true) to refresh the token and get token with claim
    }

    @GetMapping("/profile")
    @Operation(
        summary = "Get user profile",
        description = "Retrieves the profile information for a specific user by UID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "User profile retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UserDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Token UID and request UID do not match",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(schema = @Schema(hidden = true))
        )
    })
    public ResponseEntity<UserDTO> getProfile(
        @Parameter(
            description = "User ID to retrieve profile for",
            required = true
        )
        @RequestParam String uid
    ) {
        if(validateTokenWithRequest(uid))
            throw new UnAuthorizedAccessException("Token uid and request uid do not match");
        return userService.getUser(uid);
    }

    @DeleteMapping("/deregister")
    @Operation(
        summary = "Delete user account",
        description = "Permanently deletes a user account and all associated data"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "User account deleted successfully"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Token UID and request UID do not match",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid user id in the token",
            content = @Content(schema = @Schema(hidden = true))
        )
    })
    public ResponseEntity<Void> deleteUser(
        @Parameter(
            description = "User ID to delete",
            required = true
        )
        @RequestParam String uid
    ){
        if(validateTokenWithRequest(uid))
            throw new UnAuthorizedAccessException("Token uid and request uid do not match");
        return userService.deleteUser(uid);
    }

    @PatchMapping("/updateprofile")
    @Operation(
        summary = "Update user profile",
        description = "Updates the profile information for the authenticated user"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Profile updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UserDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data or validation failed",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(schema = @Schema(hidden = true))
        )
    })
    public ResponseEntity<UserDTO> updateProfile(
        @Parameter(
            description = "User profile update data",
            required = true
        )
        @Valid @RequestBody UserUpdateDTO userUpdateDTO
    ){
        SecurityContext securityContext = SecurityContextHolder.getContext();
        String tokenUid = securityContext.getAuthentication().getPrincipal().toString();
        return userService.updateUser(tokenUid, userUpdateDTO);
    }

    @PatchMapping("/updateprofile/image")
    @Operation(
        summary = "Update profile image",
        description = "Uploads and updates the profile image for the authenticated user"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Profile image updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "string")
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid image file or format",
            content = @Content(schema = @Schema(hidden = true))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized access"
        )
    })
    public ResponseEntity<String> updateProfileImage(
        @Parameter(
            description = "Profile image file (JPEG, PNG, GIF supported)",
            required = true
        )
        @RequestParam("image") MultipartFile file
    ){
        SecurityContext securityContext = SecurityContextHolder.getContext();
        String tokenUid = securityContext.getAuthentication().getPrincipal().toString();
        String imageUrl = userService.uploadProfileImage(tokenUid, file);
        return ResponseEntity.ok(imageUrl);
    }


    private boolean validateTokenWithRequest(String requestUid) {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        String tokenUid = securityContext.getAuthentication().getPrincipal().toString();
        return !tokenUid.equals(requestUid);
    }

}
