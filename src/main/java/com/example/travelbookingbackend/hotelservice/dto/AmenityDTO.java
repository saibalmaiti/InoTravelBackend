package com.example.travelbookingbackend.hotelservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AmenityDTO {
    private String id;
    private String name;
    private String imageUrl;
}
