package com.inohub.travel.carpickupservice.utils.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RouteModifiers {
    private boolean avoidTolls;
    private boolean avoidHighways;
    private boolean avoidFerries;
}