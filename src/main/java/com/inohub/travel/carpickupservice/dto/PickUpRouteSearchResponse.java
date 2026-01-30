package com.inohub.travel.carpickupservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PickUpRouteSearchResponse {
    private Long routeId;
    private String name;
    private String pickUpLocation;
    private String dropLocation;
    private Integer numberOfPeople;
    private Double price;
    private Double distance;
    private String encodedPolyline;
}
