package com.example.travelbookingbackend.hotelservice.mapper;

import com.example.travelbookingbackend.hotelservice.dto.CreateRoomRequest;
import com.example.travelbookingbackend.hotelservice.dto.RoomResponseDTO;
import com.example.travelbookingbackend.hotelservice.entity.Room;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    @Mapping(target = "pricePerNight", source = "price")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hotel", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Room toEntity(CreateRoomRequest dto);

    RoomResponseDTO toRoomResponseDTO(Room room);

    List<RoomResponseDTO> toDtoList(List<Room> rooms);
}
