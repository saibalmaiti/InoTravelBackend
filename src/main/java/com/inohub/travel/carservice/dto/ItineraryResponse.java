package com.inohub.travel.carservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItineraryResponse {
    private Long ItineraryId;
    private Integer dayNumber;
    private String title;
    private String description;
    private String imageUrl;
}
