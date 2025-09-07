package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageRefund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarPackageRefundRepo extends JpaRepository<CarPackageRefund, Long> {
}
