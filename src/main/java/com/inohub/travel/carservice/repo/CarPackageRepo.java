package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarPackageRepo extends JpaRepository<CarPackage, Long> {
}
