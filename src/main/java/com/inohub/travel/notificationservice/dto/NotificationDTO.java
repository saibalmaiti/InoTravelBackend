package com.inohub.travel.notificationservice.dto;

import com.inohub.travel.common.enums.NotificationEventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationDTO {
    private String receiverName;
    private String email;
    private String mobileNumber;
    private Map<String,Object> payload;
    private NotificationEventType notificationEventType;
}
