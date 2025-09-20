package com.inohub.travel.tourpackageservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DestinationDTO {
    @NotBlank (message = "Destination name is missing")
    private String name;

    private String state;
}
