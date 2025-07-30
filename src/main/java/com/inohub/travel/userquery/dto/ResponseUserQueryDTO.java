package com.inohub.travel.userquery.dto;

import com.inohub.travel.common.enums.QueryStatus;
import com.inohub.travel.common.enums.QueryType;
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