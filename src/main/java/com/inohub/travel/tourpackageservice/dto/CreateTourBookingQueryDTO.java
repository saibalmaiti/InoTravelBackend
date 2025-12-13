package com.inohub.travel.tourpackageservice.dto;

import com.inohub.travel.tourpackageservice.enums.TourType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;

@Data
@ToString
public class CreateTourBookingQueryDTO {
    @NotBlank(message = "Name is missing")
    private String name;
    @NotBlank(message = "Contact is missing")
    private String contact;
    @NotNull(message = "Package Id is missing")
    private Long packageId;
    @NotNull(message = "Journey Date is missing")
    private LocalDate journeyDate;
    @NotNull(message = "Number of guest is missing")
    private Integer noOfPeople;
    @NotNull(message = "Tour Type is missing")
    private TourType tourType;
    private String note;
}
