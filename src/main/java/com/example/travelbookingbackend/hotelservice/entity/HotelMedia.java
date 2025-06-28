package com.example.travelbookingbackend.hotelservice.entity;

import com.example.travelbookingbackend.common.enums.MediaType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelMedia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String mediaUrl;

    @Enumerated(EnumType.STRING)
    private MediaType type; // IMAGE or VIDEO

    @ManyToOne
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;
}