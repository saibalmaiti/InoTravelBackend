package com.inohub.travel.partnerservice.entity;

import com.inohub.travel.carservice.entity.CarPackageBooking;
import com.inohub.travel.common.enums.LedgerStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(
        name = "partner_car_package_booking",
        indexes = {
                @Index(name = "idx_car_booking_availability", columnList = "car_id, status, start_date, end_date"),
                @Index(name = "idx_car_booking_date_search", columnList = "status, start_date, end_date")
        }
)
public class PartnerCarPackageBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id")
    private CarDetails car;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "car_package_booking_id")
    private CarPackageBooking carPackageBooking;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LedgerStatus status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
