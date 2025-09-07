package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageCancellationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarPackageCancellationLogRepo extends JpaRepository<CarPackageCancellationLog, Long> {
}
