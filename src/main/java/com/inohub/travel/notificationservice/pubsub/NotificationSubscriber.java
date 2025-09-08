package com.inohub.travel.notificationservice.pubsub;

import com.inohub.travel.adminservice.dto.AdminCarPackageCancelNotificationDTO;
import com.inohub.travel.adminservice.dto.AdminHotelCancelNotificationDTO;
import com.inohub.travel.adminservice.dto.CarPackageBookingPaymentRequestDTO;
import com.inohub.travel.adminservice.dto.HotelBookingPaymentRequestDTO;
import com.inohub.travel.carservice.dto.CarPackageBookingConfirmationNotificationDTO;
import com.inohub.travel.carservice.dto.CarPackageBookingCancellationEmailDTO;
import com.inohub.travel.carservice.dto.CarPackageRefundEmailDTO;
import com.inohub.travel.common.enums.NotificationEventType;
import com.inohub.travel.common.enums.RefundStatus;
import com.inohub.travel.hotelservice.dto.BookingCancellationEmailDTO;
import com.inohub.travel.hotelservice.dto.BookingConfirmationEmailDTO;
import com.inohub.travel.hotelservice.dto.HotelRefundDTO;
import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.service.EmailSenderService;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.spring.pubsub.core.subscriber.PubSubSubscriberTemplate;
import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationSubscriber {

    private final PubSubSubscriberTemplate subscriberTemplate;
    private final TemplateEngine templateEngine;
    private final EmailSenderService emailSenderService;
    private final ObjectMapper objectMapper;

    @Value("${pubsub.subscription.name}")
    private String subscriptionName;


    @Value("${client.app.baseurl}")
    private String clientAppBaseUrl;

    @PostConstruct
    public void subscribe() {
        subscriberTemplate.subscribe(subscriptionName, this::handleMessage);
        log.info("Subscribed to: {}", subscriptionName);
    }

    private void handleMessage(BasicAcknowledgeablePubsubMessage message) {
        try {
            String json = message.getPubsubMessage().getData().toStringUtf8();
            NotificationDTO dto = objectMapper.readValue(json, NotificationDTO.class);
            log.info("Received DTO: {}", dto);
            processMessageByEvent(dto);
            message.ack();
        } catch (MailAuthenticationException ex) {
            message.ack();
            log.error("Mail Authentication Exception", ex);
        } catch (Exception ex) {
            log.error("Failed to process message", ex);
            message.nack(); // Let Pub/Sub retry
        }
    }

    private void processMessageByEvent(NotificationDTO notificationDTO) {
        Context thymeleafContext = new Context();
        NotificationEventType eventType = notificationDTO.getNotificationEventType();
        String subject = null;
        String body = null;
        switch (eventType) {
            case USER_QUERY_CREATED:
                ResponseUserQueryDTO payload = objectMapper.convertValue(notificationDTO.getPayload(), ResponseUserQueryDTO.class);
                subject = "We've received your query: " + payload.getTicketId();
                thymeleafContext.setVariable("query", payload);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("query-created", thymeleafContext);
                break;
            case QUERY_RESPONSE_CREATED:
                break;
            case PARTNER_REGISTERED:
                subject = "We’ve Received Your Partner Registration – What’s Next";
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("partner-registration-pending", thymeleafContext);
                break;
            case USER_REGISTERED:
                subject = "Your journey begins here — Welcome to Ino Travels";
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                //todo:for now no url, change to home static url once hosted
                thymeleafContext.setVariable("dashboardUrl", "#");
                body = templateEngine.process("user-welcome", thymeleafContext);
                break;
            case HOTEL_REGISTERED:
                break;
            case HOTEL_BOOKING_TOKEN_PAID:
                BookingConfirmationEmailDTO initialbookingConfirmationEmailDTO = objectMapper.convertValue(notificationDTO.getPayload(), BookingConfirmationEmailDTO.class);
                subject = "Hotel Booking Request Received – Ino Travels";
                thymeleafContext.setVariable("query", initialbookingConfirmationEmailDTO);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("hotel-booking-request-confirmation", thymeleafContext);
                break;
            case HOTEL_BOOKING_FINAL_PAYMENT_REQUEST:
                HotelBookingPaymentRequestDTO hotelBookingPaymentRequestDTO = objectMapper.convertValue(notificationDTO.getPayload(), HotelBookingPaymentRequestDTO.class);
                subject = "Your Booking is Confirmed – Complete Payment Within 48 Hours";
                thymeleafContext.setVariable("query", hotelBookingPaymentRequestDTO);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                thymeleafContext.setVariable("paymentLink", clientAppBaseUrl + "/pay-bookings?orderId=" + hotelBookingPaymentRequestDTO.getRazorPayOrderId() + "&bookingCode=" + hotelBookingPaymentRequestDTO.getBookingGroupCode());
                body = templateEngine.process("hotel-final-payment-request", thymeleafContext);
                break;
            case HOTEL_BOOKING_CONFIRMED:
                BookingConfirmationEmailDTO bookingConfirmationEmailDTO = objectMapper.convertValue(notificationDTO.getPayload(), BookingConfirmationEmailDTO.class);
                subject = "Hotel Booking Confirmation – Ino Travels";
                thymeleafContext.setVariable("query", bookingConfirmationEmailDTO);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("hotel-booking-confirmation", thymeleafContext);
                break;
            case HOTEL_BOOKING_CANCELLED:
                BookingCancellationEmailDTO bookingCancellationEmailDTO = objectMapper.convertValue(notificationDTO.getPayload(), BookingCancellationEmailDTO.class);
                subject = "Your Hotel Booking Has Been Cancelled – Check Refund Eligibility";
                thymeleafContext.setVariable("query", bookingCancellationEmailDTO);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("hotel-booking-cancelled", thymeleafContext);
                break;
            case HOTEL_BOOKING_CANCELLED_BY_ADMIN:
                AdminHotelCancelNotificationDTO adminHotelCancelNotificationDTO = objectMapper.convertValue(notificationDTO.getPayload(), AdminHotelCancelNotificationDTO.class);
                subject = "We’re Sorry, Your Hotel Booking Request Couldn’t Be Fulfilled | Booking " + adminHotelCancelNotificationDTO.getBookingId();
                thymeleafContext.setVariable("query", adminHotelCancelNotificationDTO);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("admin-rejection", thymeleafContext);
                break;
            case HOTEL_REFUND_COMPLETED:
                HotelRefundDTO hotelRefundDTO = objectMapper.convertValue(notificationDTO.getPayload(), HotelRefundDTO.class);
                subject = "Refund Processed – Booking " + hotelRefundDTO.getBookingGroupCode() + " | Ino Travels";
                thymeleafContext.setVariable("query", hotelRefundDTO);
                thymeleafContext.setVariable("isSuccess", hotelRefundDTO.getStatus().equals(RefundStatus.COMPLETED));
                thymeleafContext.setVariable("isPartialFail", hotelRefundDTO.getStatus().equals(RefundStatus.PARTIALLY_FAILED));
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("refund-completed", thymeleafContext);
                break;
            case HOTEL_CHECKIN_TOMORROW:
                subject = "Check-In Reminder – Booking " + notificationDTO.getPayload().get("bookingId");
                thymeleafContext.setVariable("query", notificationDTO.getPayload());
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("checkin-reminder", thymeleafContext);
                break;
            case CAR_PACKAGE_TOKEN_PAID:
                CarPackageBookingConfirmationNotificationDTO packageNotificationDTO = objectMapper.convertValue(notificationDTO.getPayload(), CarPackageBookingConfirmationNotificationDTO.class);
                subject = "Car Package Booking Request Received – Ino Travels";
                thymeleafContext.setVariable("query", packageNotificationDTO);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("car-package-booking-request-confirmation", thymeleafContext);
                break;
            case CAR_PACKAGE_FINAL_PAYMENT_REQUEST:
                CarPackageBookingPaymentRequestDTO carPackageBookingPaymentRequestDTO = objectMapper.convertValue(notificationDTO.getPayload(), CarPackageBookingPaymentRequestDTO.class);
                subject = "Your Booking is Confirmed – Complete Payment Within 48 Hours";
                thymeleafContext.setVariable("query", carPackageBookingPaymentRequestDTO);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                thymeleafContext.setVariable("paymentLink", clientAppBaseUrl + "/pay-bookings?orderId=" + carPackageBookingPaymentRequestDTO.getRazorPayOrderId() + "&bookingCode=" + carPackageBookingPaymentRequestDTO.getBookingGroupCode());
                body = templateEngine.process("car-package-final-payment-request", thymeleafContext);
                break;
            case CAR_PACKAGE_CONFIRMED:
                CarPackageBookingConfirmationNotificationDTO carPackageConfirmationDTO = objectMapper.convertValue(notificationDTO.getPayload(), CarPackageBookingConfirmationNotificationDTO.class);
                subject = "Car Package Booking Confirmation – Ino Travels";
                thymeleafContext.setVariable("query", carPackageConfirmationDTO);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("car-package-booking-confirmation", thymeleafContext);
                break;
            case CAR_PACKAGE_CANCELLED:
                CarPackageBookingCancellationEmailDTO carPackageCancellationEmailDTO = objectMapper.convertValue(notificationDTO.getPayload(), CarPackageBookingCancellationEmailDTO.class);
                subject = "Your Car Package Booking Has Been Cancelled – Check Refund Eligibility";
                thymeleafContext.setVariable("query", carPackageCancellationEmailDTO);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("car-package-booking-cancelled", thymeleafContext);
                break;
            case CAR_PACKAGE_CANCELLED_BY_ADMIN:
                AdminCarPackageCancelNotificationDTO adminCancelNotificationDTO = objectMapper.convertValue(notificationDTO.getPayload(), AdminCarPackageCancelNotificationDTO.class);
                subject = "We’re Sorry, Your Car Package Booking Request Couldn’t Be Fulfilled | Booking " + adminCancelNotificationDTO.getBookingId();
                thymeleafContext.setVariable("query", adminCancelNotificationDTO);
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("car-package-booking-admin-rejection", thymeleafContext);
                break;
            case CAR_PACKAGE_REFUND_COMPLETED:
                CarPackageRefundEmailDTO carPackageRefundEmailDTO = objectMapper.convertValue(notificationDTO.getPayload(), CarPackageRefundEmailDTO.class);
                subject = "Refund Processed – Booking " + carPackageRefundEmailDTO.getBookingGroupCode() + " | Ino Travels";
                thymeleafContext.setVariable("query", carPackageRefundEmailDTO);
                thymeleafContext.setVariable("isSuccess", carPackageRefundEmailDTO.getStatus().equals(RefundStatus.COMPLETED));
                thymeleafContext.setVariable("isPartialFail", carPackageRefundEmailDTO.getStatus().equals(RefundStatus.PARTIALLY_FAILED));
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("refund-completed", thymeleafContext);
                break;
            case CAR_PACKAGE_CHECKIN_TOMORROW:
                subject = "Journey Starts Tomorrow – Booking " + notificationDTO.getPayload().get("bookingId");
                thymeleafContext.setVariable("query", notificationDTO.getPayload());
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("car-package-booking-journey-reminder", thymeleafContext);
                break;
            default:
                log.error("Unknown event type: {}", eventType);
                break;
        }
        if (subject != null && notificationDTO.getEmail() != null && body != null)
            emailSenderService.send(notificationDTO.getEmail(), subject, body);
        else
            log.info("Invalid parameter to send email");
    }


}
