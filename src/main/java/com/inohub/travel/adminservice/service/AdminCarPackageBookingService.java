package com.inohub.travel.adminservice.service;

import com.inohub.travel.adminservice.dto.AwaitingCarPackageBookingDTO;
import com.inohub.travel.adminservice.mapper.AwaitingCarPackageBookingMapper;
import com.inohub.travel.carservice.entity.CarPackageBooking;
import com.inohub.travel.carservice.repo.CarPackageBookingRepo;
import com.inohub.travel.common.enums.BookingStatus;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCarPackageBookingService {
    private final CarPackageBookingRepo carPackageBookingRepo;
    private final AwaitingCarPackageBookingMapper awaitingCarPackageBookingMapper;
    public long countAwaitingCarPackageBookings() {
        return carPackageBookingRepo.countPackageBookingByStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION);
    }

    @Transactional
    public List<AwaitingCarPackageBookingDTO> getAwaitingCarPackageBookings() {
        List<CarPackageBooking> carPackageBookings = carPackageBookingRepo.findAllByStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION);
        return carPackageBookings.stream().map(awaitingCarPackageBookingMapper::toAwaitingCarPackageBookingDTO).toList();
    }


}
