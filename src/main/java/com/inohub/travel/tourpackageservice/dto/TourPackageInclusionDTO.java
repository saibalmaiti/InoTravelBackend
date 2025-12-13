package com.inohub.travel.tourpackageservice.dto;

import com.inohub.travel.carservice.enums.InclusionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageInclusionDTO {
    @NotNull(message = "Tour package inclusion/exclusion type is missing")
    private InclusionType type;
    @NotBlank(message = "Tour package inclusion/exclusion description missing")
    private String description;
}