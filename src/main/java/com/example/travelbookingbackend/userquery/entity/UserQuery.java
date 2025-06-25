package com.example.travelbookingbackend.userquery.entity;

import com.example.travelbookingbackend.common.enums.QueryStatus;
import com.example.travelbookingbackend.common.enums.QueryType;
import com.example.travelbookingbackend.profileservice.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.checkerframework.checker.units.qual.N;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_query")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserQuery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String ticketId;

    private String subject;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    private QueryStatus status;

    @Enumerated(EnumType.STRING)
    private QueryType queryType;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uid")
    private User user;

    //for public query
    private String name;
    private String email;
    private String phone;
}
