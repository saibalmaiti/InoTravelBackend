package com.example.travelbookingbackend.profileservice.entity;

import com.example.travelbookingbackend.common.enums.Role;
import com.example.travelbookingbackend.partnerService.entity.Partner;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "user_table")
public class User {
    @Id
    private String uid;

    private String name;
    private String email;
    private String phoneNumber;
    private String address;
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    private Role role;
    private boolean isActive = true;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    //Mapping for partner
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Partner partner;
}
