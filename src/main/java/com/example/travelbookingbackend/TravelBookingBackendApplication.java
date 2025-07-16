package com.example.travelbookingbackend;


import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.IOException;
@EnableScheduling
@SpringBootApplication
public class TravelBookingBackendApplication {
    @Value("${firebase.project.id}")
    private String firebaseProjectId;
    @Value(("${firebase.storage.bucket}"))
    private String firebaseStorageBucket;

    public static void main(String[] args) {
        SpringApplication.run(TravelBookingBackendApplication.class, args);
    }
    @PostConstruct
    public void init() throws IOException {
        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.getApplicationDefault())
                .setProjectId(firebaseProjectId)
                .setStorageBucket(firebaseStorageBucket)
                .build();
        if (FirebaseApp.getApps().isEmpty())
            FirebaseApp.initializeApp(options);
    }

}
