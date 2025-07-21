package com.example.travelbookingbackend.hotelservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "booking_cancellation_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingCancellationLog {

    //purpose of this entity to keep track of booking cancellation in room booking level
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // To identify which room booking this log is for
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_group_id", nullable = false, unique = true )
    private BookingGroup bookingGroup;

    @Column(nullable = false)
    private int cancelledRooms;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime cancelledAt;

    @Column(nullable = false)
    private String cancelledBy; // UID of the user who triggered the cancellation
}
