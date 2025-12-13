package com.inohub.travel.tourpackageservice.entity;


import com.inohub.travel.tourpackageservice.enums.TourType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tour_package_type")
public class TourPackageType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TourType tourType;

    @Column(nullable = false)
    private String carTypes;

    @Column(nullable = false)
    private String hotelType;

    private String sampleHotelImageUrls;

    private String sampleCarImageUrls;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tour_package_id", nullable = false)
    private TourPackage tourPackage;

    @OneToMany(mappedBy = "tourPackageType", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<TourPackageSeasonPrice> tourPackageSeasonPrices;
}