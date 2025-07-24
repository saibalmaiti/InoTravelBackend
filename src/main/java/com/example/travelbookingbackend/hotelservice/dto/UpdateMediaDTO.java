package com.example.travelbookingbackend.hotelservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateMediaDTO {
    @NotNull
    private List<String> imageUrls;
    @NotNull
    private String videoUrl;
}
