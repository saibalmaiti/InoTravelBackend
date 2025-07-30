package com.inohub.travel.userquery.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateUserQueryDTO {
    @NotBlank(message = "subject should not be empty")
    private String subject;
    @NotBlank(message = "message should not be empty")
    private String message;

    private String name;
    private String contact;
}
