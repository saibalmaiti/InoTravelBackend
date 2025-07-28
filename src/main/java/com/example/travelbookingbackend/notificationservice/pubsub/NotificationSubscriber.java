package com.example.travelbookingbackend.notificationservice.pubsub;

import com.example.travelbookingbackend.common.enums.NotificationEventType;
import com.example.travelbookingbackend.common.enums.RefundStatus;
import com.example.travelbookingbackend.hotelservice.dto.BookingCancellationEmailDTO;
import com.example.travelbookingbackend.hotelservice.dto.BookingConfirmationEmailDTO;
import com.example.travelbookingbackend.hotelservice.entity.HotelRefund;
import com.example.travelbookingbackend.notificationservice.dto.NotificationDTO;
import com.example.travelbookingbackend.notificationservice.service.EmailSenderService;
import com.example.travelbookingbackend.userquery.dto.ResponseUserQueryDTO;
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

    @PostConstruct
    public void subscribe() {
        subscriberTemplate.subscribe(subscriptionName, this::handleMessage);
        System.out.println("Subscribed to: " + subscriptionName);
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
            case HOTEL_REFUND_COMPLETED:
                HotelRefund hotelRefund = objectMapper.convertValue(notificationDTO.getPayload(), HotelRefund.class);
                subject = "Refund Processed Successfully – Booking " + hotelRefund.getBookingGroupCode() + " | Ino Travels";
                thymeleafContext.setVariable("query", hotelRefund);
                thymeleafContext.setVariable("isSuccess", hotelRefund.getStatus().equals(RefundStatus.COMPLETED));
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("refund-completed", thymeleafContext);
                break;
            case HOTEL_CHECKIN_TOMORROW:
                subject = "Check-In Reminder – Booking " + notificationDTO.getPayload().get("bookingId");
                thymeleafContext.setVariable("query", notificationDTO.getPayload());
                thymeleafContext.setVariable("name", notificationDTO.getReceiverName() != null ? notificationDTO.getReceiverName() : "");
                body = templateEngine.process("checkin-reminder", thymeleafContext);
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
