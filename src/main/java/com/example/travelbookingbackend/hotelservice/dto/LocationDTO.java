package com.example.travelbookingbackend.hotelservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LocationDTO {
    @NotBlank(message = "state should not be blank")
    private String state;
    @NotBlank(message = "district should not be blank")
    private String district;
    @NotBlank(message = "city should not be blank")
    private String city;
    @NotBlank(message = "Area should not be blank")
    private String area;
    @NotBlank(message = "pincode should not be blank")
    private String pincode;
}