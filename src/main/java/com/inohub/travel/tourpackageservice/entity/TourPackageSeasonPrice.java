package com.inohub.travel.tourpackageservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "tour_package_season_price")
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageSeasonPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Links to package + tour type combination
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tour_package_type_id", nullable = false)
    private TourPackageType tourPackageType;

    @Column(nullable = false)
    private Integer startMonth; // 1 = Jan, 12 = Dec

    @Column(nullable = false)
    private Integer endMonth; // e.g. March-May (3–5)

    @Column(nullable = false)
    private Double price;

    private Boolean isActive = true;
}