package com.inohub.travel.carservice.service;

import com.inohub.travel.carservice.dto.CarPackageBookingResponse;
import com.inohub.travel.carservice.dto.CreateCarPackageBookingDTO;
import com.inohub.travel.carservice.entity.CarPackageBooking;
import com.inohub.travel.carservice.entity.CarPackageBookingPayments;
import com.inohub.travel.carservice.entity.CarPackageSeasonPrice;
import com.inohub.travel.carservice.repo.CarPackageBookingPaymentsRepo;
import com.inohub.travel.carservice.repo.CarPackageBookingRepo;
import com.inohub.travel.carservice.repo.CarPackageSeasonPriceRepo;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.common.enums.PaymentStatus;
import com.inohub.travel.common.enums.PaymentType;
import com.inohub.travel.common.exception.CarPackageBookingCreationException;
import com.inohub.travel.common.exception.PaymentProcessingException;
import com.inohub.travel.common.util.RazorpayUtil;
import com.inohub.travel.profileservice.entity.User;
import com.inohub.travel.profileservice.repository.UserRepo;
import com.razorpay.Order;
import com.razorpay.RazorpayException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.inohub.travel.common.constants.AppConstants.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrivateCarPackageService {
    private final CarPackageSeasonPriceRepo carPackageSeasonPriceRepo;
    private final UserRepo userRepo;
    private final RazorpayUtil razorpayUtil;
    private final CarPackageBookingRepo carPackageBookingRepo;
    private final CarPackageBookingPaymentsRepo carPackageBookingPaymentsRepo;

    @Transactional
    public CarPackageBookingResponse createCarPackageBooking(CreateCarPackageBookingDTO createCarPackageBookingDTO) {
        try {
            CarPackageSeasonPrice carPackageSeasonPrice = carPackageSeasonPriceRepo.findById(createCarPackageBookingDTO.getSeasonId()).orElseThrow(() -> new IllegalArgumentException("No valid package or price found"));
            User user = userRepo.findById(createCarPackageBookingDTO.getUid()).orElseThrow(() -> new IllegalArgumentException("No valid user found"));
            if (createCarPackageBookingDTO.getJourneyStartDate().isBefore(LocalDate.now().plusDays(1)))
                throw new IllegalArgumentException("Journey start date cannot be before " + LocalDate.now().plusDays(1));
            LocalDate journeyStartDate = createCarPackageBookingDTO.getJourneyStartDate();
            LocalDate journeyEndDate = journeyStartDate.plusDays(carPackageSeasonPrice.getCarPackageCarType().getCarPackage().getDurationDays());
            if(carPackageSeasonPrice.getStartMonth() > journeyStartDate.getMonthValue() || carPackageSeasonPrice.getEndMonth() < journeyStartDate.getMonthValue())
                throw new IllegalArgumentException("Season price choose doesn't match journey date");
            double totalPrice = carPackageSeasonPrice.getPrice();
            String bookingGroupCode = generateBookingGroupCode();
            //creating razorpay order
            double initialPayment = Math.max((totalPrice * COMMISSION_PERCENTAGE), DEFAULT_INITIAL_CAR_PACKAGE_PAYMENT);
            Order razorpayOrder = razorpayUtil.createOrder((int) (initialPayment * 100), "INR", bookingGroupCode, "CAR", PaymentType.TOKEN);
            //creating a booking
            CarPackageBooking carPackageBooking = new CarPackageBooking();
            carPackageBooking.setBookingGroupCode(bookingGroupCode);
            carPackageBooking.setUser(user);
            carPackageBooking.setJourneyStartDate(journeyStartDate);
            carPackageBooking.setJourneyEndDate(journeyEndDate);
            carPackageBooking.setStatus(BookingStatus.PENDING);
            carPackageBooking.setTotalPrice(totalPrice);
            carPackageBooking.setExpiryAt(LocalDateTime.now().plus(INTIAL_BOOKING_EXPIRY_DURATION));
            carPackageBooking.setCarPackageSeasonPrice(carPackageSeasonPrice);
            carPackageBookingRepo.save(carPackageBooking);
            //create payment entry
            CarPackageBookingPayments carPackageBookingPayments = new CarPackageBookingPayments();
            carPackageBookingPayments.setCarPackageBooking(carPackageBooking);
            carPackageBookingPayments.setAmount(initialPayment);
            carPackageBookingPayments.setPaymentType(PaymentType.TOKEN);
            carPackageBookingPayments.setRazorpayOrderId(razorpayOrder.get("id"));
            carPackageBookingPayments.setStatus(PaymentStatus.PENDING);
            carPackageBookingPaymentsRepo.save(carPackageBookingPayments);

            CarPackageBookingResponse carPackageBookingResponse = new CarPackageBookingResponse();
            carPackageBookingResponse.setBookingGroupCode(carPackageBooking.getBookingGroupCode());
            carPackageBookingResponse.setRazorpayOrderId(carPackageBookingPayments.getRazorpayOrderId());
            carPackageBookingResponse.setTotalAmount(totalPrice);
            carPackageBookingResponse.setInitialAmount(initialPayment);
            carPackageBookingPayments.setCreatedAt(carPackageBooking.getCreatedAt());
            return carPackageBookingResponse;
        } catch (IllegalArgumentException e) {
            log.error("Car Package Booking failed: {}", e.getMessage());
            throw e;
        } catch (RazorpayException e) {
            log.error("Razorpay order creation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during car package booking: {}", e.getMessage());
            throw new CarPackageBookingCreationException("An error occurred while processing your booking. Please try again.");
        }
    }

    private String generateBookingGroupCode() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE); // yyyyMMdd
        String randomPart = RandomStringUtils.randomAlphanumeric(6).toUpperCase();
        return "CPB-" + date + "-" + randomPart;
    }
}
