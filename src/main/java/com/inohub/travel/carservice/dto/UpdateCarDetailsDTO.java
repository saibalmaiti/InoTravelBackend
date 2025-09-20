package com.inohub.travel.carservice.dto;

import com.inohub.travel.carservice.enums.CarType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCarDetailsDTO {
    private Long carId;
    private CarType carType;
    private String carName;
    private Integer capacity;
    private Integer luggageCapacity;
    private Boolean acAvailable;
    private String notes;
    private List<UpdateSeasonPriceDTO> carPrices;
}
