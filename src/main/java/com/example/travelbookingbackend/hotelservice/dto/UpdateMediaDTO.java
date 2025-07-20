package com.example.travelbookingbackend.hotelservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateMediaDTO {
    private List<String> imageUrls;
    private String videoUrl;
}
