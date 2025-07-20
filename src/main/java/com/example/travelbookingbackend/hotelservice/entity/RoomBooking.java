package com.example.travelbookingbackend.hotelservice.entity;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "room_bookings")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class RoomBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Optional: You can also generate ULID/UUID for bookingCode
    @Column(nullable = false, unique = true)
    private String bookingCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(nullable = false)
    private int numberOfRooms;

    @Column(nullable = false)
    private int numberOfGuests;

    @Column(nullable = false)
    private LocalDate checkIn;

    @Column(nullable = false)
    private LocalDate checkOut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    private double totalPrice;

    private String userId; // Firebase UID, if using Firebase

    // Unique Razorpay Order ID for reference
    @Column(unique = true)
    private String razorpayOrderId;

    // Payment ID from Razorpay, set after confirmation
    private String razorpayPaymentId;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
