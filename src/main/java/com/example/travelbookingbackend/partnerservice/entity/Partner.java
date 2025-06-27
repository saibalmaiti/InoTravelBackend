package com.example.travelbookingbackend.partnerservice.entity;

import com.example.travelbookingbackend.common.enums.PartnerStatus;
import com.example.travelbookingbackend.profileservice.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "partners")
public class Partner {

    @Id
    private String id; // same as User.id (shared primary key)

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    @Column(nullable = false)
    private String gstNumber;

    private String panNumber;

    @Enumerated(EnumType.STRING)
    private PartnerStatus status = PartnerStatus.PENDING;

    private String rejectionReason;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

//    @OneToMany(mappedBy = "partner", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<Hotel> hotels = new ArrayList<>();
//
//    @OneToMany(mappedBy = "partner", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<Car> cars = new ArrayList<>();
}