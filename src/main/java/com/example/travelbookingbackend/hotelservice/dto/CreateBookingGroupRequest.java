package com.example.travelbookingbackend.hotelservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingGroupRequest {
    @Valid
    @NotEmpty(message = "At least one room must be booked")
    private List<CreateBookingRequest> roomBookings;
}
