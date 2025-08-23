package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageInclusion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarPackageInclusionRepo extends JpaRepository<CarPackageInclusion, Long> {
}
