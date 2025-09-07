package com.inohub.travel.adminservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminCarPackageCancelNotificationDTO {
    private String bookingId;
    private String packageName;
    private String destination;
    private Integer durationDays;
    private LocalDate startDate;
    private Double refundAmount;
}
