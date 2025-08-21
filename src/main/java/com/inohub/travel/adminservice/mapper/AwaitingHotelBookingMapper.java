package com.inohub.travel.adminservice.mapper;

import com.inohub.travel.adminservice.dto.AwaitingHotelBookingDTO;
import com.inohub.travel.hotelservice.entity.BookingGroup;
import com.inohub.travel.hotelservice.entity.RoomBookingV2;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface AwaitingHotelBookingMapper {

    @Mapping(target = "phoneNumber", ignore = true)
    @Mapping(target = "hotelName", source = "hotel.name")
    @Mapping(target = "checkOutDate", ignore = true)
    @Mapping(target = "checkInDate", ignore = true)
    @Mapping(target = "bookingId", source = "id")
    @Mapping(target = "roomBookings", ignore = true)
    AwaitingHotelBookingDTO toAwaitingHotelBookingDTO(BookingGroup bookingGroup);

    default AwaitingHotelBookingDTO toAwaitingHotelBookingDTOWithAll(BookingGroup bookingGroup) {
        AwaitingHotelBookingDTO awaitingHotelBookingDTO = toAwaitingHotelBookingDTO(bookingGroup);
        awaitingHotelBookingDTO.setPhoneNumber(bookingGroup.getHotel().getPhone() != null ? bookingGroup.getHotel().getPhone() : bookingGroup.getHotel().getPartner().getUser().getPhoneNumber());
        List<RoomBookingV2> roomBookings = bookingGroup.getRoomBookings();
        if (!roomBookings.isEmpty()) {
            awaitingHotelBookingDTO.setCheckInDate(roomBookings.get(0).getCheckIn());
            awaitingHotelBookingDTO.setCheckOutDate(roomBookings.get(0).getCheckOut());
        }
        awaitingHotelBookingDTO.setRoomBookings(roomBookings.stream()
                .map(roomBookingV2 -> {
                    Map<String, String> roomBookingMap = new HashMap<>();
                    roomBookingMap.put("roomType", roomBookingV2.getRoom().getName());
                    roomBookingMap.put("count", String.valueOf(roomBookingV2.getNumberOfRooms()));
                    return roomBookingMap;
                })
                .collect(Collectors.toList()));
        return awaitingHotelBookingDTO;
    }
}
