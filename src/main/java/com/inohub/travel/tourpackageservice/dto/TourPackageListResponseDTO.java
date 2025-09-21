package com.inohub.travel.tourpackageservice.dto;

import com.inohub.travel.common.entity.Destination;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageListResponseDTO {
    private Long packageId;
    private String title;
    private String description;
    private Integer durationDays;
    private String thumbnailUrl;
    private String pickupLocation;
    private String dropLocation;
    private Destination destination;
    private Boolean isActive;
}
