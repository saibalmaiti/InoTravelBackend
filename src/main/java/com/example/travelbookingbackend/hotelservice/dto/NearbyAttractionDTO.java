package com.example.travelbookingbackend.hotelservice.dto;

import com.example.travelbookingbackend.common.enums.AttractionType;
import lombok.Data;

@Data
public class NearbyAttractionDTO {
    private String name;
    private AttractionType type;
    private String distance;
}