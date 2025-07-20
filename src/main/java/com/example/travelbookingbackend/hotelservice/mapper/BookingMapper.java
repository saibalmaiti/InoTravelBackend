package com.example.travelbookingbackend.hotelservice.mapper;

import com.example.travelbookingbackend.hotelservice.dto.BookingResponseDTO;
import com.example.travelbookingbackend.hotelservice.dto.CombinedBookingResponseDTO;
import com.example.travelbookingbackend.hotelservice.dto.CreateBookingRequest;
import com.example.travelbookingbackend.hotelservice.dto.RoomBookingResponseDTO;
import com.example.travelbookingbackend.hotelservice.entity.BookingGroup;
import com.example.travelbookingbackend.hotelservice.entity.RoomBooking;
import com.example.travelbookingbackend.hotelservice.entity.RoomBookingV2;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BookingMapper {
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "room", ignore = true)
    @Mapping(target = "razorpayPaymentId", ignore = true)
    @Mapping(target = "razorpayOrderId", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "checkIn", source = "checkInDate")
    @Mapping(target = "bookingCode", ignore = true)
    @Mapping(target = "checkOut", source = "checkOutDate")
    RoomBooking toEntity(CreateBookingRequest createBookingRequest);

    @Mapping(target = "bookingId", source = "bookingCode")
    @Mapping(target = "amount", source = "totalPrice")
    BookingResponseDTO toDto(RoomBooking roomBooking);

    @Mapping(source = "room.name", target = "roomName")
    @Mapping(source = "bookingCode", target = "roomBookingCode")
    RoomBookingResponseDTO toRoomBookingResponseDTO(RoomBookingV2 booking);

    @Mapping(target = "hotelName", ignore = true)
    @Mapping(target = "roomBookingsList", ignore = true)
    @Mapping(target = "numberOfGuests", ignore = true)
    @Mapping(target = "checkOut", ignore = true)
    @Mapping(target = "checkIn", ignore = true)
    @Mapping(source = "bookingGroup.bookingGroupCode", target = "bookingGroupCode")
    @Mapping(source = "bookingGroup.status", target = "status")
    @Mapping(source = "bookingGroup.totalPrice", target = "totalPrice")
    @Mapping(source = "bookingGroup.razorpayPaymentId", target = "razorpayPaymentId")
    CombinedBookingResponseDTO toCombinedBookingResponseDTO(BookingGroup bookingGroup);

    default CombinedBookingResponseDTO toCombinedBookingResponseDTOWithDetails(BookingGroup group) {
        CombinedBookingResponseDTO dto = toCombinedBookingResponseDTO(group);
        List<RoomBookingV2> roomBookings = group.getRoomBookings();

        if (!roomBookings.isEmpty()) {
            dto.setHotelName(roomBookings.get(0).getRoom().getHotel().getName());
            dto.setNumberOfGuests(roomBookings.get(0).getNumberOfGuests());
            dto.setCheckIn(roomBookings.get(0).getCheckIn());
            dto.setCheckOut(roomBookings.get(0).getCheckOut());
        }

        List<RoomBookingResponseDTO> bookingDTOs = roomBookings.stream()
                .map(this::toRoomBookingResponseDTO)
                .toList();

        dto.setRoomBookingsList(bookingDTOs);
        return dto;
    }
}
