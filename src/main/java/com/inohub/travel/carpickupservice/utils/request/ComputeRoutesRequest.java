package com.inohub.travel.carpickupservice.utils.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ComputeRoutesRequest {

    private LocationWrapper origin;
    private LocationWrapper destination;
    private String travelMode;
    private String routingPreference;
    private boolean computeAlternativeRoutes;
    private RouteModifiers routeModifiers;
    private String languageCode;
    private String units;
}
