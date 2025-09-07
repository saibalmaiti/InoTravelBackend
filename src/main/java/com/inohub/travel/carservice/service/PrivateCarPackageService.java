package com.inohub.travel.carservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inohub.travel.carservice.dto.CarPackageBookingConfirmationNotificationDTO;
import com.inohub.travel.carservice.dto.CarPackageBookingResponse;
import com.inohub.travel.carservice.dto.CombinedCarPackageBookingResponseDTO;
import com.inohub.travel.carservice.dto.CreateCarPackageBookingDTO;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.carservice.mapper.CarPackageMapper;
import com.inohub.travel.carservice.repo.CarPackageBookingPaymentsRepo;
import com.inohub.travel.carservice.repo.CarPackageBookingRepo;
import com.inohub.travel.carservice.repo.CarPackageSeasonPriceRepo;
import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.dto.PaymentConfirmationRequest;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.common.enums.NotificationEventType;
import com.inohub.travel.common.enums.PaymentStatus;
import com.inohub.travel.common.enums.PaymentType;
import com.inohub.travel.common.exception.*;
import com.inohub.travel.common.util.RazorpayUtil;
import com.inohub.travel.hotelservice.dto.CombinedBookingResponseDTO;
import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.pubsub.NotificationPublisher;
import com.inohub.travel.profileservice.entity.User;
import com.inohub.travel.profileservice.repository.UserRepo;
import com.razorpay.Order;
import com.razorpay.RazorpayException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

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

    private final ObjectMapper mapper;
    private final NotificationPublisher notificationPublisher;
    private final CarPackageMapper carPackageMapper;

    @Transactional
    public CarPackageBookingResponse createCarPackageBooking(CreateCarPackageBookingDTO createCarPackageBookingDTO, String uid) {
        try {
            CarPackageSeasonPrice carPackageSeasonPrice = carPackageSeasonPriceRepo.findById(createCarPackageBookingDTO.getSeasonId()).orElseThrow(() -> new IllegalArgumentException("No valid package or price found"));
            User user = userRepo.findById(uid).orElseThrow(() -> new IllegalArgumentException("No valid user found"));
            if (createCarPackageBookingDTO.getJourneyStartDate().isBefore(LocalDate.now().plusDays(1)))
                throw new IllegalArgumentException("Journey start date cannot be before " + LocalDate.now().plusDays(1));
            LocalDate journeyStartDate = createCarPackageBookingDTO.getJourneyStartDate();
            LocalDate journeyEndDate = journeyStartDate.plusDays(carPackageSeasonPrice.getCarPackageCarType().getCarPackage().getDurationDays());
            if(carPackageSeasonPrice.getValidTo()!=null || !carPackageSeasonPrice.getCarPackageCarType().getIsActive())
                throw new InvalidRequestException("Package price or Car chosen is not active");
            if (carPackageSeasonPrice.getStartMonth() > journeyStartDate.getMonthValue() || carPackageSeasonPrice.getEndMonth() < journeyStartDate.getMonthValue())
                throw new IllegalArgumentException("Season price choose doesn't match journey date");
            double totalPrice = carPackageSeasonPrice.getPrice();
            String bookingGroupCode = generateBookingGroupCode();
            //creating razorpay order
            double initialPayment = Math.max((totalPrice * COMMISSION_PERCENTAGE), DEFAULT_INITIAL_CAR_PACKAGE_PAYMENT);
            Order razorpayOrder = razorpayUtil.createOrder((int) (initialPayment * 100), "INR", bookingGroupCode, "CAR-PACKAGE", PaymentType.TOKEN);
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
            CarPackageBooking savedCarPackageBooking = carPackageBookingRepo.save(carPackageBooking);
            //create payment entry
            CarPackageBookingPayments carPackageBookingPayments = new CarPackageBookingPayments();
            carPackageBookingPayments.setCarPackageBooking(carPackageBooking);
            carPackageBookingPayments.setAmount(initialPayment);
            carPackageBookingPayments.setPaymentType(PaymentType.TOKEN);
            carPackageBookingPayments.setRazorpayOrderId(razorpayOrder.get("id"));
            carPackageBookingPayments.setStatus(PaymentStatus.PENDING);
            carPackageBookingPaymentsRepo.save(carPackageBookingPayments);

            CarPackageBookingResponse carPackageBookingResponse = new CarPackageBookingResponse();
            carPackageBookingResponse.setBookingGroupCode(savedCarPackageBooking.getBookingGroupCode());
            carPackageBookingResponse.setRazorpayOrderId(carPackageBookingPayments.getRazorpayOrderId());
            carPackageBookingResponse.setTotalAmount(totalPrice);
            carPackageBookingResponse.setInitialAmount(initialPayment);
            carPackageBookingResponse.setStatus(savedCarPackageBooking.getStatus().name());
            carPackageBookingResponse.setCreatedAt(savedCarPackageBooking.getCreatedAt());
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

    @Transactional
    public LocalDateTime confirmCarPackagePaymentFromClient(PaymentConfirmationRequest request) {
        try {
            CarPackageBookingPayments carPackageBookingPayments = carPackageBookingPaymentsRepo.findByRazorpayOrderId(request.getRazorpayOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Payment Record not found with the order id"));
            CarPackageBooking carPackageBooking = carPackageBookingPayments.getCarPackageBooking();
            // 2. Check if already confirmed by webhook
            if (carPackageBooking.getStatus() != BookingStatus.PENDING && carPackageBooking.getStatus() != BookingStatus.AWAITING_CUSTOMER_PAYMENT) {
                log.info("Booking group already confirmed by webhook");
                return carPackageBookingPayments.getPaidAt();
            }
            boolean validSignature = razorpayUtil.validatePayment(request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature());
            if (!validSignature) {
                throw new InvalidRequestException("Payment signature is invalid. Possible fraud attempt.");
            }
            return confirmCarPackagePayment(carPackageBooking, carPackageBookingPayments, request.getRazorpayPaymentId(), "CLIENT");
        } catch (ResourceNotFoundException e) {
            log.error("Payment confirmation failed for car package: {}", e.getMessage());
            throw e;
        } catch (RazorpayException e) {
            log.error("Razorpay payment validation failed for car package: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during confirming payment of id {} with issue {}", request.getRazorpayOrderId(), e.getMessage());
            throw new CarPackageBookingCreationException("An error occurred while confirming your car package payment. Please try again.");
        }
    }

    @Transactional
    public void confirmCarPackagePaymentFromWebhook(String razorpayOrderId, String razorpayPaymentId) {
        try {
            CarPackageBookingPayments carPackageBookingPayments = carPackageBookingPaymentsRepo.findByRazorpayOrderId(razorpayOrderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Payment Record not found with the order id"));
            CarPackageBooking carPackageBooking = carPackageBookingPayments.getCarPackageBooking();
            if (carPackageBooking.getStatus() != BookingStatus.PENDING && carPackageBooking.getStatus() != BookingStatus.AWAITING_CUSTOMER_PAYMENT) {
                log.info("Booking group already confirmed by client. Skipping webhook.");
                return;
            }
            confirmCarPackagePayment(carPackageBooking, carPackageBookingPayments, razorpayPaymentId, "WEBHOOK");
        } catch (ResourceNotFoundException e) {
            log.error("Payment confirmation failed for car package: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during webhook payment confirming of id {} with issue {}", razorpayOrderId, e.getMessage());
            throw new CarPackageBookingCreationException("An error occurred while confirming your car package payment. Please try again.");
        }
    }

    private LocalDateTime confirmCarPackagePayment(CarPackageBooking carPackageBooking, CarPackageBookingPayments carPackageBookingPayments, String razorpayPaymentId, String source) {
        LocalDateTime paidAt = LocalDateTime.now();
        CarPackageCarType carPackageCarType = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType();
        CarPackage carPackage = carPackageCarType.getCarPackage();
        CarType carType = carPackageCarType.getCarType();
        if (BookingStatus.PENDING.equals(carPackageBooking.getStatus()) && PaymentType.TOKEN.equals(carPackageBookingPayments.getPaymentType())) {
            carPackageBooking.setStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION);
            carPackageBookingPayments.setRazorpayPaymentId(razorpayPaymentId);
            carPackageBookingPayments.setPaidAt(paidAt);
            carPackageBookingPayments.setStatus(PaymentStatus.SUCCESS);
            carPackageBookingRepo.save(carPackageBooking);
            carPackageBookingPaymentsRepo.save(carPackageBookingPayments);
            //send notification
            sendCarPackageBookingNotification(carPackageBooking, carPackage, carType, NotificationEventType.CAR_PACKAGE_TOKEN_PAID, carPackageBookingPayments.getAmount());
            log.info("Token payment confirmation for Car Package booking from {} for package {}", source, carPackageBooking.getBookingGroupCode());
            return paidAt;
        } else if (BookingStatus.AWAITING_CUSTOMER_PAYMENT.equals(carPackageBooking.getStatus()) && PaymentType.FINAL.equals(carPackageBookingPayments.getPaymentType())) {
            carPackageBooking.setStatus(BookingStatus.CONFIRMED);
            carPackageBookingPayments.setRazorpayPaymentId(razorpayPaymentId);
            carPackageBookingPayments.setPaidAt(paidAt);
            carPackageBookingPayments.setStatus(PaymentStatus.SUCCESS);
            carPackageBookingRepo.save(carPackageBooking);
            carPackageBookingPaymentsRepo.save(carPackageBookingPayments);
            //send notification
            sendCarPackageBookingNotification(carPackageBooking, carPackage, carType, NotificationEventType.CAR_PACKAGE_CONFIRMED, carPackageBookingPayments.getAmount());
            log.info("Final payment confirmation for Car Package booking from {} for package {}", source, carPackageBooking.getBookingGroupCode());
            return paidAt;
        } else
            throw new IllegalStateException("Bookings are or payment types are not in supported status");
    }
    private void sendCarPackageBookingNotification(CarPackageBooking carPackageBooking, CarPackage carPackage, CarType carType, NotificationEventType notificationEventType, Double paidPrice) {
        User user = carPackageBooking.getUser();
        NotificationDTO notificationDTO = new NotificationDTO();
        CarPackageBookingConfirmationNotificationDTO packageNotificationDTO = new CarPackageBookingConfirmationNotificationDTO();
        packageNotificationDTO.setBookingGroupCode(carPackageBooking.getBookingGroupCode());
        packageNotificationDTO.setPackageName(carPackage.getTitle());
        packageNotificationDTO.setDestination(carPackage.getDestination().getName() +", "+carPackage.getDestination().getState());
        packageNotificationDTO.setJourneyDate(carPackageBooking.getJourneyStartDate());
        packageNotificationDTO.setDurationDays(carPackage.getDurationDays());
        packageNotificationDTO.setCarModel(carType.getCarName());
        packageNotificationDTO.setCarCapacity(carType.getCapacity());
        packageNotificationDTO.setTotalPrice(carPackageBooking.getTotalPrice());
        packageNotificationDTO.setPaidPrice(paidPrice);
        if(user != null) {
            notificationDTO.setReceiverName(user.getName());
            notificationDTO.setEmail(user.getEmail());
            notificationDTO.setMobileNumber(user.getPhoneNumber());
            notificationDTO.setNotificationEventType(notificationEventType);
            Map<String, Object> payloadMap = mapper.convertValue(packageNotificationDTO, new TypeReference<>() {
            });
            notificationDTO.setPayload(payloadMap);
            notificationPublisher.publishNotification(notificationDTO);
        } else
            log.error("Could not find customer details while sending car package booking/request confirmation notification");
    }

    public PaginatedResponse<CombinedCarPackageBookingResponseDTO> getAllBookingsOfUser(String uid, int page, int size, List<BookingStatus> statuses) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<CarPackageBooking> carPackageBookings;
        User user = userRepo.findById(uid).orElseThrow(()-> new UserDoesnotExistsException("User not found"));
        if (statuses != null) {
            carPackageBookings = carPackageBookingRepo.findByUserAndStatusIn(user, statuses, pageable);
        }
        else {
            carPackageBookings = carPackageBookingRepo.findByUser(user, pageable);
        }
        if (carPackageBookings.isEmpty()) throw new ResourceNotFoundException("No booking found under user");
        List<CombinedCarPackageBookingResponseDTO> content = carPackageBookings.getContent().stream().map(carPackageMapper::toCombinedCarPackageBookingResponseDto).toList();
        PaginatedResponse<CombinedCarPackageBookingResponseDTO> response = new PaginatedResponse<>();
        response.setContent(content);
        response.setPageNumber(page);
        response.setPageSize(size);
        response.setTotalElements(carPackageBookings.getTotalElements());
        response.setTotalPages(carPackageBookings.getTotalPages());
        response.setLast(carPackageBookings.isLast());
        return response;
    }
}
