package com.example.travelbookingbackend.hotelservice.entity;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "booking_group")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String bookingGroupCode; // e.g., BKG-GRP-20250704-XYZ123

    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status; // PENDING, CONFIRMED, PARTIALLY_CONFIRMED, CANCELLED

    private double totalPrice;

    @Column(unique = true)
    private String razorpayOrderId;

    private String razorpayPaymentId;

    private LocalDateTime paidAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "bookingGroup", cascade = CascadeType.ALL)
    private List<RoomBookingV2> roomBookings;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;
}
