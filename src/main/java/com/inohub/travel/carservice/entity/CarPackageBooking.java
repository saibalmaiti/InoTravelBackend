package com.inohub.travel.carservice.entity;

import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.partnerservice.entity.PartnerCarPackageBooking;
import com.inohub.travel.profileservice.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(name = "car_package_booking")
@AllArgsConstructor
@NoArgsConstructor
public class CarPackageBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String bookingGroupCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDate journeyStartDate;

    @Column(nullable = false)
    private LocalDate journeyEndDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    @Column(nullable = false)
    private double totalPrice;

    @OneToMany(mappedBy = "carPackageBooking", cascade = CascadeType.ALL)
    private List<CarPackageBookingPayments> carPackageBookingPayments;

    private LocalDateTime expiryAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_package_season_id", nullable = false)
    private CarPackageSeasonPrice carPackageSeasonPrice;

    @OneToOne(mappedBy = "carPackageBooking", cascade = CascadeType.ALL)
    private PartnerCarPackageBooking partnerBooking;

}
