package com.example.travelbookingbackend.notificationservice;

import com.example.travelbookingbackend.common.enums.NotificationEventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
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
