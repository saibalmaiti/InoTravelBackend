package com.example.travelbookingbackend.hotelservice.service;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.example.travelbookingbackend.common.enums.LedgerStatus;
import com.example.travelbookingbackend.common.exception.BookingProcessingException;
import com.example.travelbookingbackend.common.exception.InvalidRequestException;
import com.example.travelbookingbackend.common.exception.ResourceNotFoundException;
import com.example.travelbookingbackend.common.exception.RoomUnavailableException;
import com.example.travelbookingbackend.hotelservice.dto.BookingResponseDTO;
import com.example.travelbookingbackend.hotelservice.dto.CreateBookingRequest;
import com.example.travelbookingbackend.hotelservice.entity.Hotel;
import com.example.travelbookingbackend.hotelservice.entity.Room;
import com.example.travelbookingbackend.hotelservice.entity.RoomBooking;
import com.example.travelbookingbackend.hotelservice.entity.RoomBookingLedger;
import com.example.travelbookingbackend.hotelservice.mapper.BookingMapper;
import com.example.travelbookingbackend.hotelservice.repo.HotelRepo;
import com.example.travelbookingbackend.hotelservice.repo.RoomBookingLedgerRepo;
import com.example.travelbookingbackend.hotelservice.repo.RoomBookingRepo;
import com.example.travelbookingbackend.hotelservice.repo.RoomRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrivateRoomBookingService {
    private final RoomRepo roomRepo;
    private final HotelRepo hotelRepo;
    private final RoomBookingRepo roomBookingRepo;
    private final RoomBookingLedgerRepo roomBookingLedgerRepo;
    private final BookingMapper bookingMapper;

    //need to add razorpayclient later
    @Transactional
    public BookingResponseDTO bookRoom(CreateBookingRequest request, String uid, Long hotelId) {
        try {
            //Room id validation
            Room room = roomRepo.findById(request.getRoomId()).orElseThrow(
                    () -> new ResourceNotFoundException("Room not found"));
            //hotel id validation
            Hotel hotel = room.getHotel();
            if (hotel == null)
                throw new InvalidRequestException("Hotel not found");
            if (!hotel.getId().equals(hotelId))
                throw new InvalidRequestException("Room Does not belong to hotel");

            LocalDate checkIn = request.getCheckInDate();
            LocalDate checkOut = request.getCheckOutDate();
            int numRooms = request.getNumberOfRooms();
            //date validation
            if (checkIn == null || checkOut == null || checkIn.isAfter(checkOut) || checkIn.isBefore(LocalDate.now()) || checkIn.isEqual(checkOut)) {
                throw new InvalidRequestException("Invalid check-in or check-out dates");
            }
            // Check room availability for each date in range
            List<LocalDate> dates = checkIn.datesUntil(checkOut).toList();
            for (LocalDate date : dates) {
                int bookedCount = roomBookingLedgerRepo.getTotalBookedCountByRoomIdAndDateAndStatusIn(
                        room.getId(), date, List.of(LedgerStatus.PENDING, LedgerStatus.CONFIRMED)
                );
                if (bookedCount + numRooms > room.getTotalRooms()) {
                    throw new RoomUnavailableException("Only " + (room.getTotalRooms() - bookedCount) + " Room available for date: " + date);
                }
            }
            log.info("Room with id {} is available for the dates checkin:{} - checkout:{}", room.getId(), checkIn, checkOut);

            // Calculate price
            long numNights = ChronoUnit.DAYS.between(checkIn, checkOut);
            double totalAmount = room.getPricePerNight()
                    .multiply(BigDecimal.valueOf(numRooms))
                    .multiply(BigDecimal.valueOf(numNights)).doubleValue();
            //generate a booking id
            String bookingCode = generateBookingId();

            // todo:Razorpay order creation
            //        JSONObject options = new JSONObject();
            //        options.put("amount", totalAmount * 100); // in paise
            //        options.put("currency", "INR");
            //        options.put("receipt", "order_rcptid_" + booking.getId());
            //        options.put("payment_capture", 1);
            //        Order razorpayOrder = razorpayClient.Orders.create(options);


            //create a room booking
            RoomBooking roomBooking = bookingMapper.toEntity(request);
            roomBooking.setUserId(uid);
            roomBooking.setRoom(room);
            roomBooking.setStatus(BookingStatus.PENDING);
            roomBooking.setTotalPrice(totalAmount);
            roomBooking.setBookingCode(bookingCode);
            //        roomBooking.setRazorpayOrderId(razorpayOrder.get("id"));
            RoomBooking createdBooking = roomBookingRepo.save(roomBooking);
            log.info("Booking created: {}", createdBooking.getBookingCode());

            // Create ledger entries
            int count = 0;
            for (LocalDate date : dates) {
                roomBookingLedgerRepo.upsertLedger(room.getId(), roomBooking.getId(), date, numRooms, LedgerStatus.PENDING.name());
                count++;
            }
            log.info(" {} : Ledger entries created", count);

            return bookingMapper.toDto(createdBooking);
        } catch (ResourceNotFoundException | RoomUnavailableException | InvalidRequestException e) {
            log.warn("Booking failed: {}", e.getMessage());
            throw e;
        } catch (DataIntegrityViolationException e) {
            log.error("Ledger constraint violation or duplicate insert: {}", e.getMessage(), e);
            throw new RoomUnavailableException("Selected rooms are no longer available. Please try again.");

        } catch (Exception e) {
            log.error("Unexpected error during booking", e);
            throw new BookingProcessingException("An error occurred while processing your booking. Please try again.");
        }
    }

    private String generateBookingId() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE); // yyyyMMdd
        String randomPart = RandomStringUtils.randomAlphanumeric(6).toUpperCase();
        return "HBK-" + date + "-" + randomPart;
    }
}
