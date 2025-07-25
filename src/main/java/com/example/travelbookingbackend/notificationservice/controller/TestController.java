package com.example.travelbookingbackend.notificationservice.controller;

import com.example.travelbookingbackend.notificationservice.dto.NotificationDTO;
import com.example.travelbookingbackend.notificationservice.pubsub.NotificationPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/public")
@RequiredArgsConstructor
public class TestController {
    private final NotificationPublisher notificationPublisher;

    @PostMapping("/publish-test")
    public void publishTest(@RequestBody NotificationDTO notificationDTO) {
        notificationPublisher.publishNotification(notificationDTO);
    }

}
