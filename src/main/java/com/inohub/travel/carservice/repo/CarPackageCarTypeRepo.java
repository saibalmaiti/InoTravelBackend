package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageCarType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarPackageCarTypeRepo extends JpaRepository<CarPackageCarType, Long> {
}
