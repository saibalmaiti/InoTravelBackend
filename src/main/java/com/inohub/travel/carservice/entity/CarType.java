package com.inohub.travel.carservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "car_type", uniqueConstraints = @UniqueConstraint(
        columnNames = {"car_type", "car_name"}
))
public class CarType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "car_type", nullable = false, length = 50)
    private com.inohub.travel.carservice.enums.CarType carType;

    @Column(name = "car_name", length = 100)
    private String carName; // e.g., "Innova Crysta"

    @Column(nullable = false)
    private Integer capacity; // passenger count

    @Column(name = "luggage_capacity")
    private Integer luggageCapacity; // number of bags

    @Column(name = "ac_available", nullable = false)
    private Boolean acAvailable = true;

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true; // toggle availability

    @Column(length = 500)
    private String notes;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}