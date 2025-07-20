package com.example.travelbookingbackend.userquery.dto;

import com.example.travelbookingbackend.common.enums.QueryStatus;
import com.example.travelbookingbackend.common.enums.QueryType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResponseUserQueryDTO {
    private String ticketId;
    private String subject;
    private String message;
    private QueryStatus status;
    private QueryType queryType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}