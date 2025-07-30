package com.inohub.travel.hotelservice.dto;

import lombok.Data;

import java.util.List;

@Data
public class PublicHotelResponseDTO extends HotelResponseDTO {
    List<RoomResponseDTO> rooms;
}
