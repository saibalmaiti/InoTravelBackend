package com.inohub.travel.carpickupservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PickUpDropLocationsDTO {
    private Long id;
    private String name;
    private double lat;
    private double lng;
}
