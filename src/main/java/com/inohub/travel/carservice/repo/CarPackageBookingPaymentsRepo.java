package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageBookingPayments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CarPackageBookingPaymentsRepo extends JpaRepository<CarPackageBookingPayments, Long> {
    Optional<CarPackageBookingPayments> findByRazorpayOrderId(String razorpayOrderId);
}
