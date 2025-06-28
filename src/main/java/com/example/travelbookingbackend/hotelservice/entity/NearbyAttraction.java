package com.example.travelbookingbackend.hotelservice.entity;

import com.example.travelbookingbackend.common.enums.AttractionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NearbyAttraction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private AttractionType type;

    private String distance; // Optional, e.g., "3km"

    @ManyToOne
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;
}
