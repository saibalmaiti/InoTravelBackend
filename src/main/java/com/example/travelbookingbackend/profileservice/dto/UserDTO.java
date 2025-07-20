package com.example.travelbookingbackend.profileservice.dto;

import com.example.travelbookingbackend.common.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    @NotBlank(message = "Firebase uid is required")
    private String uid;

    @NotBlank(message = "Name if the user is required")
    private String name;
    @Email(message = "Email should be valid")
    private String email;
    @Pattern(regexp = "^$|^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
    private String phoneNumber;
    private String imageUrl;

    private String address;

    private Role role;
    private LocalDateTime createdAt;
}
