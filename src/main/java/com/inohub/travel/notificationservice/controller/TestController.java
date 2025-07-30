package com.inohub.travel.notificationservice.controller;

import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.pubsub.NotificationPublisher;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/public")
@RequiredArgsConstructor
@Hidden
public class TestController {
    private final NotificationPublisher notificationPublisher;

    @PostMapping("/publish-test")
    public void publishTest(@RequestBody NotificationDTO notificationDTO) {
        notificationPublisher.publishNotification(notificationDTO);
    }

}
