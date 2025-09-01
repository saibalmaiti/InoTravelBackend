package com.inohub.travel.carservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateCarPackageBookingDTO {
    @NotNull
    private Long seasonId;
    @NotNull
    private String uid;
    @NotNull
    private LocalDate journeyStartDate;


}
