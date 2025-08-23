package com.inohub.travel.carservice.dto;

import com.inohub.travel.carservice.enums.CarType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarTypeDTO {
    private CarType carType;          // e.g. "SUV", "SEDAN", "HATCHBACK", "TEMPO_TRAVELLER", "MINI_BUS"
    @Size(max = 100)
    private String carName;           // e.g. "Innova Crysta" (optional)
    @NotNull
    @Min(1)
    private Integer capacity;         // passengers
    @Min(0)
    private Integer luggageCapacity;  // bags
    @NotNull
    private Boolean acAvailable;      // e.g. true
    @Size(max = 500)
    private String notes;

    //every car type for a route have a price
    @NotNull
    @Valid
    private List<SeasonPriceDTO> prices;
}
