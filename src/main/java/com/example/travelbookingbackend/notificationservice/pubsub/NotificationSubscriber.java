package com.example.travelbookingbackend.notificationservice.pubsub;

import com.example.travelbookingbackend.notificationservice.NotificationDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.spring.pubsub.core.subscriber.PubSubSubscriberTemplate;
import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationSubscriber {

    private final PubSubSubscriberTemplate subscriberTemplate;
    private final ObjectMapper objectMapper;

    @Value("${pubsub.subscription.name}")
    private String subscriptionName;

    @PostConstruct
    public void subscribe() {
        subscriberTemplate.subscribe(subscriptionName, this::handleMessage);
        System.out.println("Subscribed to: " + subscriptionName);
    }

    private void handleMessage(BasicAcknowledgeablePubsubMessage message) {
        try {
            String json = message.getPubsubMessage().getData().toStringUtf8();
            NotificationDTO dto = objectMapper.readValue(json, NotificationDTO.class);
            log.info("Received DTO: {}", dto);

            // TODO: process DTO

            message.ack();
        } catch (Exception ex) {
            log.error("Failed to process message", ex);
            message.nack(); // Let Pub/Sub retry
        }
    }


}
