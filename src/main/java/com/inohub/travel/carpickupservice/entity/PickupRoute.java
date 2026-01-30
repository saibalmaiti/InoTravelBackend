package com.inohub.travel.carpickupservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PickupRoute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(nullable = false)
    private Double basePrice;

    @Column(nullable = false)
    private Double perKmRate;

    @Column(nullable = false)
    private Integer numberOfPeople;

    private boolean isActive = true;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "pickup_route_pickup_locations",
            joinColumns = @JoinColumn(name = "pickup_route_id"),
            inverseJoinColumns = @JoinColumn(name = "location_id")
    )
    private List<PickUpDropLocations> pickUpLocations;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "pickup_route_drop_locations",
            joinColumns = @JoinColumn(name = "pickup_route_id"),
            inverseJoinColumns = @JoinColumn(name = "location_id")
    )
    private List<PickUpDropLocations> dropLocations;
}
