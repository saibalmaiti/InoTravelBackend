package com.inohub.travel.carservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inohub.travel.carservice.dto.*;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.carservice.mapper.CarPackageMapper;
import com.inohub.travel.carservice.repo.*;
import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.dto.PaymentConfirmationRequest;
import com.inohub.travel.common.enums.*;
import com.inohub.travel.common.exception.*;
import com.inohub.travel.common.util.RazorpayUtil;
import com.inohub.travel.hotelservice.dto.HotelRefundDTO;
import com.inohub.travel.hotelservice.entity.BookingGroup;
import com.inohub.travel.hotelservice.entity.HotelRefund;
import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.pubsub.NotificationPublisher;
import com.inohub.travel.partnerservice.entity.PartnerCarPackageBooking;
import com.inohub.travel.partnerservice.repository.PartnerCarPackageBookingRepo;
import com.inohub.travel.profileservice.entity.User;
import com.inohub.travel.profileservice.repository.UserRepo;
import com.razorpay.Order;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collector;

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
    private final CarPackageCancellationLogRepo carPackageCancellationLogRepo;
    private final CarPackageRefundRepo carPackageRefundRepo;

    private final ObjectMapper mapper;
    private final NotificationPublisher notificationPublisher;
    private final CarPackageMapper carPackageMapper;
    private final PartnerCarPackageBookingRepo partnerCarPackageBookingRepo;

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

            //changing partner booking record status
            PartnerCarPackageBooking partnerCarPackageBooking = carPackageBooking.getPartnerBooking();
            partnerCarPackageBooking.setStatus(LedgerStatus.CONFIRMED);
            partnerCarPackageBookingRepo.save(partnerCarPackageBooking);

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

    @Transactional
    public void cancelCarPackageBooking(@Valid CancelCarPackageBookingRequest cancelCarPackageBookingRequest, String uid) {
        try {
            CarPackageBooking carPackageBooking = carPackageBookingRepo.findByBookingGroupCode(cancelCarPackageBookingRequest.getBookingGroupCode()).orElseThrow(()-> new ResourceNotFoundException("Booking with booking group code not found"));
            if(!carPackageBooking.getUser().getUid().equals(uid)) {
                throw new UnAuthorizedAccessException("This booking does not belong to the user");
            }
            // Check if already cancelled
            if (carPackageBooking.getStatus() == BookingStatus.CANCELLED || carPackageBooking.getStatus() == BookingStatus.REJECTED || carPackageBooking.getStatus() == BookingStatus.EXPIRED)
                throw new InvalidRequestException("This booking has already been cancelled or rejected by admin");
            // Cancel only if confirmed
            if (carPackageBooking.getStatus() != BookingStatus.CONFIRMED && carPackageBooking.getStatus() != BookingStatus.AWAITING_ADMIN_CONFIRMATION && carPackageBooking.getStatus() != BookingStatus.AWAITING_CUSTOMER_PAYMENT)
                throw new InvalidRequestException("Only paid rooms can be cancelled");
            if (carPackageBooking.getStatus() == BookingStatus.AWAITING_CUSTOMER_PAYMENT && LocalDateTime.now().isAfter(carPackageBooking.getExpiryAt()))
                throw new InvalidRequestException("Your booking request has expired");
            List<CarPackageBookingPayments> bookingPayments = carPackageBooking.getCarPackageBookingPayments();
            BookingStatus initialBookingStatus = carPackageBooking.getStatus();
            // Update booking group status
            carPackageBooking.setStatus(BookingStatus.CANCELLED);
            carPackageBookingRepo.save(carPackageBooking);
            // Save cancellation reason (if provided)
            CarPackageCancellationLog logEntry = CarPackageCancellationLog.builder()
                    .carPackageBooking(carPackageBooking)
                    .cancelledBy(uid)
                    .reason(cancelCarPackageBookingRequest.getCancelReason())
                    .cancelledAt(LocalDateTime.now())
                    .build();
            carPackageCancellationLogRepo.save(logEntry);

            //change partner booking record status
            PartnerCarPackageBooking partnerCarPackageBooking = carPackageBooking.getPartnerBooking();
            partnerCarPackageBooking.setStatus(LedgerStatus.CANCELLED);
            partnerCarPackageBookingRepo.save(partnerCarPackageBooking);

            //issue refund and keep entries
            double refundAmount = 0.0;
            boolean eligibleForRefund = true;
            if (initialBookingStatus == BookingStatus.CONFIRMED) {
                /* Currently the refund policy is full refund if canceled on or before 10 days, this rule applies to only confirm bookings*/
                eligibleForRefund = LocalDate.now().isBefore(carPackageBooking.getJourneyStartDate().minusDays(FULL_CAR_PACKAGE_REFUND_LIMIT));
                if (eligibleForRefund) {
                    log.info("Issuing refund for full amount and booking code: {}", carPackageBooking.getBookingGroupCode());
                    List<CarPackageRefund> carPackageRefunds = new ArrayList<>();
                    for(CarPackageBookingPayments carPackageBookingPayment : bookingPayments) {
                        //todo:work around if one refund got some issue stop or retry
                        Refund refund = razorpayUtil.createRefund((int) carPackageBookingPayment.getAmount() * 100, carPackageBookingPayment.getRazorpayPaymentId(), "CAR-PACKAGE");
                        CarPackageRefund carPackageRefund = new CarPackageRefund();
                        carPackageRefund.setBookingGroupCode(carPackageBooking.getBookingGroupCode());
                        carPackageRefund.setRazorpayPaymentId(carPackageBookingPayment.getRazorpayPaymentId());
                        carPackageRefund.setRazorpayRefundId(refund.get("id"));
                        carPackageRefund.setRefundAmount(carPackageBookingPayment.getAmount());
                        carPackageRefund.setStatus(RefundStatus.INITIATED);
                        carPackageRefunds.add(carPackageRefund);
                        refundAmount += carPackageBookingPayment.getAmount();
                    }
                    carPackageRefundRepo.saveAll(carPackageRefunds);
                } else
                    log.info("No refund for booking code: {}, exceeded refund limit", carPackageBooking.getBookingGroupCode());
            } else {
                log.info("Issuing refund for token amount and booking code: {}", carPackageBooking.getBookingGroupCode());
                List<CarPackageRefund> carPackageRefunds = new ArrayList<>();
                for(CarPackageBookingPayments carPackageBookingPayment : bookingPayments) {
                    if (carPackageBookingPayment.getPaymentType() == PaymentType.TOKEN) {
                        Refund refund = razorpayUtil.createRefund((int) carPackageBookingPayment.getAmount() * 100, carPackageBookingPayment.getRazorpayPaymentId(), "CAR-PACKAGE");
                        CarPackageRefund carPackageRefund = new CarPackageRefund();
                        carPackageRefund.setBookingGroupCode(carPackageBooking.getBookingGroupCode());
                        carPackageRefund.setRazorpayPaymentId(carPackageBookingPayment.getRazorpayPaymentId());
                        carPackageRefund.setRazorpayRefundId(refund.get("id"));
                        carPackageRefund.setRefundAmount(carPackageBookingPayment.getAmount());
                        carPackageRefund.setStatus(RefundStatus.INITIATED);
                        carPackageRefunds.add(carPackageRefund);
                        refundAmount += carPackageBookingPayment.getAmount();
                    }
                }
                carPackageRefundRepo.saveAll(carPackageRefunds);
            }
            //send notification
            sendCarPackageBookingCancellationNotification(carPackageBooking, eligibleForRefund, refundAmount);
        } catch (InvalidRequestException | UnAuthorizedAccessException e) {
            log.error("Error cancelling booking: {}", e.getMessage());
            throw e;
        } catch (RazorpayException e) {
            //todo: need check how to determine if the wallet balance is low
            log.error("Razorpay refund creation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (Exception e) {
            log.error("UnexpectedError cancelling booking: {}", e.getMessage());
            throw new CarPackageBookingCreationException("Unexpected error cancelling booking");
        }
    }

    private void sendCarPackageBookingCancellationNotification(CarPackageBooking carPackageBooking, boolean eligibleForRefund, double refundAmount) {
        CarPackage carPackage = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType().getCarPackage();
        CarPackageBookingCancellationEmailDTO carPackageCancellationEmailDTO = new CarPackageBookingCancellationEmailDTO();
        carPackageCancellationEmailDTO.setBookingId(carPackageBooking.getBookingGroupCode());
        carPackageCancellationEmailDTO.setPackageTitle(carPackage.getTitle());
        carPackageCancellationEmailDTO.setDestination(carPackage.getDestination().getName() + ", " + carPackage.getDestination().getState());
        carPackageCancellationEmailDTO.setStartDate(carPackageBooking.getJourneyStartDate());
        carPackageCancellationEmailDTO.setEligibleForRefund(eligibleForRefund);
        carPackageCancellationEmailDTO.setRefundAmount(refundAmount);
        User customer = carPackageBooking.getUser();
        NotificationDTO notificationDTO = new NotificationDTO();
        if(customer != null) {
            notificationDTO.setReceiverName(customer.getName());
            notificationDTO.setEmail(customer.getEmail());
            notificationDTO.setMobileNumber(customer.getPhoneNumber());
            notificationDTO.setNotificationEventType(NotificationEventType.CAR_PACKAGE_CANCELLED);
            Map<String, Object> payloadMap = mapper.convertValue(carPackageCancellationEmailDTO, new TypeReference<>() {
            });
            notificationDTO.setPayload(payloadMap);
            notificationPublisher.publishNotification(notificationDTO);
        } else
            log.error("Could not find customer details while sending car package booking cancellation notification");
    }

    public CancelStatusResponse getRefundStatus(String uid, String bookingCode) {
        CarPackageBooking carPackageBooking = carPackageBookingRepo.findByBookingGroupCode(bookingCode).orElseThrow(() -> new ResourceNotFoundException("Car package booking not found"));
        if(!carPackageBooking.getUser().getUid().equals(uid))
            throw new UnAuthorizedAccessException("This booking does not belong to the user");
        if (carPackageBooking.getStatus() != BookingStatus.CANCELLED && carPackageBooking.getStatus() != BookingStatus.REJECTED)
            throw new InvalidRequestException("This booking is not cancelled");
        CarPackageCancellationLog carPackageCancellationLog = carPackageCancellationLogRepo.findByCarPackageBooking(carPackageBooking).orElseThrow(()->new ResourceNotFoundException("Car Package Booking cancellation log not found"));
        List<CarPackageRefund> carPackageRefunds = carPackageRefundRepo.findAllByBookingGroupCode(bookingCode);
        if(carPackageRefunds == null || carPackageRefunds.isEmpty())
            throw new ResourceNotFoundException("Car package booking refund record not found");
        RefundStatus combinedRefundStatus = getCombinedRefundStatus(carPackageRefunds);
        double refundAmount = 0.0;
        double refundPending = carPackageRefunds.stream().mapToDouble(CarPackageRefund::getRefundAmount).sum();
        double refundFailed = 0.0;
        String failureReason = null;
        switch (combinedRefundStatus) {
            case COMPLETED -> {
                refundAmount = refundPending;
                refundPending = 0.0;
            }
            case PARTIALLY_COMPLETED -> {
                refundAmount = carPackageRefunds.stream().filter(carPackageRefund -> carPackageRefund.getStatus() == RefundStatus.COMPLETED).mapToDouble(CarPackageRefund::getRefundAmount).sum();
                refundPending -= refundAmount;
            }
            case PARTIALLY_FAILED -> {
                refundAmount = carPackageRefunds.stream().filter(carPackageRefund -> carPackageRefund.getStatus() == RefundStatus.COMPLETED).mapToDouble(CarPackageRefund::getRefundAmount).sum();
                refundFailed = carPackageRefunds.stream().filter(carPackageRefund -> carPackageRefund.getStatus() == RefundStatus.FAILED).mapToDouble(CarPackageRefund::getRefundAmount).sum();
                refundPending = refundPending - refundAmount - refundFailed;
                failureReason = combineFailureReasons(carPackageRefunds);
            }
            case FAILED -> {
                refundFailed = refundPending;
                refundPending = 0.0;
                failureReason = combineFailureReasons(carPackageRefunds);
            }
        }
        CancelStatusResponse cancelStatusResponse = new CancelStatusResponse();
        cancelStatusResponse.setRefundStatus(combinedRefundStatus);
        cancelStatusResponse.setCancelReason(carPackageCancellationLog.getReason());
        cancelStatusResponse.setCancelAt(carPackageCancellationLog.getCancelledAt());
        cancelStatusResponse.setRefundAmount(refundAmount);
        cancelStatusResponse.setRefundPending(refundPending);
        cancelStatusResponse.setRefundFailed(refundFailed);
        cancelStatusResponse.setFailureReason(failureReason);
        return cancelStatusResponse;
    }

    private RefundStatus getCombinedRefundStatus(List<CarPackageRefund> carPackageRefunds) {
        RefundStatus combinedStatus;
        boolean hasInitialized = false;
        boolean hasCompleted = false;
        boolean hasFailed = false;
        for (CarPackageRefund refund : carPackageRefunds) {
            switch (refund.getStatus()) {
                case INITIATED:
                    hasInitialized = true;
                    break;
                case COMPLETED:
                    hasCompleted = true;
                    break;
                case FAILED:
                    hasFailed = true;
                    break;
            }
        }
        if (hasFailed && !hasInitialized && !hasCompleted) {
            combinedStatus = RefundStatus.FAILED;
        } else if (hasCompleted && !hasInitialized && !hasFailed) {
            combinedStatus = RefundStatus.COMPLETED;
        } else if (hasInitialized && !hasCompleted && !hasFailed) {
            combinedStatus = RefundStatus.INITIATED;
        } else if (hasFailed) {
            combinedStatus = RefundStatus.PARTIALLY_FAILED;
        } else if (hasCompleted) {
            combinedStatus = RefundStatus.PARTIALLY_COMPLETED;
        } else {
            throw new IllegalStateException("Unexpected status combination");
        }
        return combinedStatus;
    }

    private String combineFailureReasons(List<CarPackageRefund> carPackageRefunds) {
        return carPackageRefunds.stream()
                .map(CarPackageRefund::getFailureReason)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collector.of(
                        ArrayList<String>::new,
                        List::add,
                        (left, right) -> {
                            left.addAll(right);
                            return left;
                        },
                        reasons -> {
                            if (reasons.isEmpty()) {
                                return "";
                            } else if (reasons.size() == 1) {
                                return reasons.get(0);
                            } else if (reasons.size() == 2) {
                                return reasons.get(0) + " and " + reasons.get(1);
                            } else {
                                return String.join(", ", reasons.subList(0, reasons.size() - 1))
                                        + ", and " + reasons.get(reasons.size() - 1);
                            }
                        }
                ));
    }

    public void updateRefundStatus(String refundId, String paymentId,RefundStatus refundStatus, String reason) {
        CarPackageRefund carPackageRefund = carPackageRefundRepo.findByRazorpayRefundId(refundId).orElseThrow(() -> new ResourceNotFoundException("Refund record not found"));
        if(!carPackageRefund.getRazorpayPaymentId().equals(paymentId))
            throw new InvalidRequestException("Payment id mismatch");
        carPackageRefund.setStatus(refundStatus);
        if (reason != null)
            carPackageRefund.setFailureReason(reason);
        carPackageRefundRepo.save(carPackageRefund);
        sendRefundCompleteNotification(carPackageRefund);
    }

    private void sendRefundCompleteNotification(CarPackageRefund carPackageRefund) {
        CarPackageBooking carPackageBooking = carPackageBookingRepo.findByBookingGroupCode(carPackageRefund.getBookingGroupCode()).orElse(null);
        if(carPackageBooking != null) {
            List<CarPackageRefund> carPackageRefunds = carPackageRefundRepo.findAllByBookingGroupCode(carPackageRefund.getBookingGroupCode());
            boolean allCompleted = true;
            boolean allFailed = true;
            boolean noInitiated = true;
            for (CarPackageRefund refund : carPackageRefunds) {
                RefundStatus status = refund.getStatus();
                if (status != RefundStatus.COMPLETED)
                    allCompleted = false;
                if (status != RefundStatus.FAILED)
                    allFailed = false;
                if (status == RefundStatus.INITIATED)
                    noInitiated = false;
                // Early exit if all three are already false
                if (!allCompleted && !allFailed && !noInitiated)
                    break;
            }
            if(noInitiated) {
                CarPackageRefundEmailDTO carPackageRefundEmailDTO = new CarPackageRefundEmailDTO();
                carPackageRefundEmailDTO.setBookingGroupCode(carPackageRefund.getBookingGroupCode());
                carPackageRefundEmailDTO.setRefundAmount(carPackageRefunds.stream().mapToDouble(CarPackageRefund::getRefundAmount).sum());
                if(allCompleted) {
                    log.info("Car package refund completed successfully, Booking code: {}", carPackageBooking.getBookingGroupCode());
                    carPackageRefundEmailDTO.setStatus(RefundStatus.COMPLETED);
                }
                else if(allFailed) {
                    log.error("Car package refund failed, Booking code: {}", carPackageBooking.getBookingGroupCode());
                    carPackageRefundEmailDTO.setStatus(RefundStatus.FAILED);
                    carPackageRefundEmailDTO.setFailureReason(combineFailureReasons(carPackageRefunds));
                }
                else {
                    log.error("Car package refund partially failed, Booking code: {}", carPackageBooking.getBookingGroupCode());
                    carPackageRefundEmailDTO.setStatus(RefundStatus.PARTIALLY_FAILED);
                    carPackageRefundEmailDTO.setFailureReason(combineFailureReasons(carPackageRefunds));
                    carPackageRefundEmailDTO.setFailedAmount(carPackageRefunds.stream().filter(refund -> refund.getStatus() == RefundStatus.FAILED).mapToDouble(CarPackageRefund::getRefundAmount).sum());
                }
                Map<String, Object> payloadMap = mapper.convertValue(carPackageRefundEmailDTO, new TypeReference<>() {
                });

                User customer = carPackageBooking.getUser();
                if (customer != null) {
                    NotificationDTO notificationDTO = new NotificationDTO();
                    notificationDTO.setReceiverName(customer.getName());
                    notificationDTO.setEmail(customer.getEmail());
                    notificationDTO.setMobileNumber(customer.getPhoneNumber());
                    notificationDTO.setNotificationEventType(NotificationEventType.CAR_PACKAGE_REFUND_COMPLETED);
                    notificationDTO.setPayload(payloadMap);
                    notificationPublisher.publishNotification(notificationDTO);
                } else
                    log.error("Could not find customer details while sending car package refund completion notification");
            } else
                log.info("Skipping mail sending as whole refund is not completed. Booking Code: {}", carPackageBooking.getBookingGroupCode());
        }
        else
            log.error("Could not find booking details while sending car package refund completion notification");
    }
}
