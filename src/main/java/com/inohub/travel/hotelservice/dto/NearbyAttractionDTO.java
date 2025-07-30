package com.inohub.travel.hotelservice.dto;

import com.inohub.travel.common.enums.AttractionType;
import lombok.Data;

@Data
public class NearbyAttractionDTO {
    private String name;
    private AttractionType type;
    private String distance;
}