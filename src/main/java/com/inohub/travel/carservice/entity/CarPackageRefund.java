package com.inohub.travel.carservice.entity;

import com.inohub.travel.common.enums.RefundStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "car_package_refund")
public class CarPackageRefund {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String bookingGroupCode;

    @Column(nullable = false)
    private String razorpayPaymentId;

    @Column(nullable = false)
    private String razorpayRefundId;

    @Column(nullable = false)
    private double refundAmount;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RefundStatus status; // INITIATED, FAILED, COMPLETED

    private String failureReason;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
