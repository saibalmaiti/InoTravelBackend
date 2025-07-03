package com.example.travelbookingbackend.hotelservice.mapper;

import com.example.travelbookingbackend.hotelservice.dto.BookingResponseDTO;
import com.example.travelbookingbackend.hotelservice.dto.CreateBookingRequest;
import com.example.travelbookingbackend.hotelservice.entity.RoomBooking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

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
}
