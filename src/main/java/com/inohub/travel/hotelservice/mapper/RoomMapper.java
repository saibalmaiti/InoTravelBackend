package com.inohub.travel.hotelservice.mapper;

import com.inohub.travel.hotelservice.dto.CreateRoomRequest;
import com.inohub.travel.hotelservice.dto.RoomResponseDTO;
import com.inohub.travel.hotelservice.entity.Room;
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
