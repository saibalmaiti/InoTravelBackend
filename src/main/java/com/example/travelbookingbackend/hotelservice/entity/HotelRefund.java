package com.example.travelbookingbackend.hotelservice.entity;

import com.example.travelbookingbackend.common.enums.RefundStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
public class HotelRefund {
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