package com.example.travelbookingbackend.notificationservice.pubsub;

import com.example.travelbookingbackend.notificationservice.dto.NotificationDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationPublisher {

    private final PubSubTemplate pubSubTemplate;
    private final ObjectMapper objectMapper;

    @Value("${pubsub.topic.name}")
    private String topicName;

    public void publishNotification(NotificationDTO notificationDTO) {
        try {
            String message = objectMapper.writeValueAsString(notificationDTO);
            pubSubTemplate.publish(topicName, message);
            log.info("Message published to topic: {} with payload: {}",topicName, message);
        } catch (JsonProcessingException e) {
            log.error("Error while Publishing Notification for event: {} with error: {}", notificationDTO.getNotificationEventType(), e.getMessage());
        }
    }
}
