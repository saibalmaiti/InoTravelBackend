package com.example.travelbookingbackend.hotelservice.entity;

import com.example.travelbookingbackend.partnerservice.entity.Partner;
import com.example.travelbookingbackend.common.entity.Location;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


import java.time.LocalDateTime;
import java.util.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "hotels")
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String about;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;

    @Column(nullable = false)
    private String address;

    private Double latitude;


    private Double longitude;

    // Normalized location
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    // Tags like: Family-Friendly, Couple-Friendly, etc.
    @ManyToMany
    @JoinTable(
            name = "hotel_tag_mapping",
            joinColumns = @JoinColumn(name = "hotel_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<HotelTag> tags = new HashSet<>();

    // Common amenities like Wi-Fi, Parking, etc.
    @ManyToMany
    @JoinTable(
            name = "hotel_amenity_mapping",
            joinColumns = @JoinColumn(name = "hotel_id"),
            inverseJoinColumns = @JoinColumn(name = "amenity_id")
    )
    private Set<Amenity> amenities = new HashSet<>();

    // Media: photos and video
    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HotelMedia> mediaList = new ArrayList<>();

    // Nearby attractions
    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NearbyAttraction> nearbyAttractions = new ArrayList<>();

    // Will be added later — keep reference for now
//    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<Room> rooms = new ArrayList<>();

    // Ratings (one-to-many if you allow multiple user ratings)
//    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<HotelRating> ratings = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
