package com.inohub.travel.hotelservice.mapper;

import com.inohub.travel.hotelservice.dto.CombinedBookingResponseDTO;
import com.inohub.travel.hotelservice.dto.HotelBookingPaymentDTO;
import com.inohub.travel.hotelservice.dto.RoomBookingResponseDTO;
import com.inohub.travel.hotelservice.entity.BookingGroup;
import com.inohub.travel.hotelservice.entity.HotelBookingPayment;
import com.inohub.travel.hotelservice.entity.RoomBookingV2;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface BookingMapper {


    @Mapping(source = "room.name", target = "roomName")
    @Mapping(source = "bookingCode", target = "roomBookingCode")
    RoomBookingResponseDTO toRoomBookingResponseDTO(RoomBookingV2 booking);

    HotelBookingPaymentDTO toHotelBookingPaymentDTO(HotelBookingPayment booking);

    @Mapping(target = "paidAt", ignore = true)
    @Mapping(target = "expiredAt", source = "expiryAt")
    @Mapping(target = "hotelContact", ignore = true)
    @Mapping(target = "hotelAddress", ignore = true)
    @Mapping(target = "hotelName", ignore = true)
    @Mapping(target = "roomBookingsList", ignore = true)
    @Mapping(target = "numberOfGuests", ignore = true)
    @Mapping(target = "checkOut", ignore = true)
    @Mapping(target = "checkIn", ignore = true)
    @Mapping(source = "bookingGroup.bookingGroupCode", target = "bookingGroupCode")
    @Mapping(source = "bookingGroup.status", target = "status")
    @Mapping(source = "bookingGroup.totalPrice", target = "totalPrice")
    CombinedBookingResponseDTO toCombinedBookingResponseDTO(BookingGroup bookingGroup);

    default CombinedBookingResponseDTO toCombinedBookingResponseDTOWithDetails(BookingGroup group) {
        CombinedBookingResponseDTO dto = toCombinedBookingResponseDTO(group);
        List<RoomBookingV2> roomBookings = group.getRoomBookings();
        List<HotelBookingPayment> hotelBookingPayments = group.getPayments();
        if(hotelBookingPayments != null && !hotelBookingPayments.isEmpty()) {
            List<HotelBookingPaymentDTO> paymentDTOS = hotelBookingPayments.stream().map(this::toHotelBookingPaymentDTO).toList();
            LocalDateTime latestPaidAt = hotelBookingPayments.stream()
                    .map(HotelBookingPayment::getPaidAt)
                    .filter(Objects::nonNull)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);
            dto.setPayments(paymentDTOS);
            dto.setPaidAt(latestPaidAt);
        }
        dto.setHotelName(group.getHotel().getName());
        dto.setHotelContact(group.getHotel().getPhone() != null ? group.getHotel().getPhone() : group.getHotel().getPartner().getUser().getPhoneNumber());
        dto.setHotelAddress(group.getHotel().getAddress());
        if (!roomBookings.isEmpty()) {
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
