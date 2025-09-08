package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageRefund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarPackageRefundRepo extends JpaRepository<CarPackageRefund, Long> {
    List<CarPackageRefund> findAllByBookingGroupCode(String bookingGroupCode);
    Optional<CarPackageRefund> findByRazorpayRefundId(String razorpayRefundId);
}
