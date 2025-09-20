package com.inohub.travel.carservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "car_package_cancellation_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarPackageCancellationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_package_booking_group_id", nullable = false, unique = true )
    private CarPackageBooking carPackageBooking;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime cancelledAt;

    @Column(nullable = false)
    private String cancelledBy;
}
