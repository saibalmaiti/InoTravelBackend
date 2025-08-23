package com.inohub.travel.carservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItineraryDTO {
    @NotNull
    private Integer dayNumber;

    @NotBlank
    private String title;

    private String description;
    private String imageUrl;
}
