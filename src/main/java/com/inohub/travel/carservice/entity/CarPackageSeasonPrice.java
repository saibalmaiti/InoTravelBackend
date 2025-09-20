package com.inohub.travel.carservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "car_package_season_price")
@AllArgsConstructor
@NoArgsConstructor
public class CarPackageSeasonPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Links to package + car type combination
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "car_package_car_type_id", nullable = false)
    private CarPackageCarType carPackageCarType;

    @Column(nullable = false)
    private Integer startMonth; // 1 = Jan, 12 = Dec

    @Column(nullable = false)
    private Integer endMonth; // e.g. March-May (3–5)

    @Column(nullable = false)
    private Double price;

    private Boolean isActive = true;

    @Column(name = "valid_from", nullable = false)
    private LocalDateTime validFrom;

    @Column(name = "valid_to")
    private LocalDateTime validTo;
}