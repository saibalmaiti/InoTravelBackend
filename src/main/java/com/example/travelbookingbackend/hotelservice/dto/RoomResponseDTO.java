package com.example.travelbookingbackend.hotelservice.dto;

import lombok.Data;

import java.util.List;

@Data
public class RoomResponseDTO {
    private Long id;
    private String name;
    private int maxOccupancy;
    private int totalRooms;
    private double pricePerNight;
    private List<String> features;
    private List<String> imageUrls;
}