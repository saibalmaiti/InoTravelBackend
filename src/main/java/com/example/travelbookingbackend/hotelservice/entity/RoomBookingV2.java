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
@Table(name = "room_bookings_v2")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomBookingV2 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String bookingCode; // e.g., BKG-20250704-ABC123

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private BookingGroup bookingGroup;

    @Column(nullable = false)
    private int numberOfRooms;

    @Column(nullable = false)
    private int cancelledRooms = 0;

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

    @Column(nullable = false)
    private String uid;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
