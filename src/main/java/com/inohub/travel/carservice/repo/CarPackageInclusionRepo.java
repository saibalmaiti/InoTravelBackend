package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackage;
import com.inohub.travel.carservice.entity.CarPackageInclusion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarPackageInclusionRepo extends JpaRepository<CarPackageInclusion, Long> {
    List<CarPackageInclusion> findAllByCarPackage(CarPackage carPackage);

    void deleteAllByCarPackage(CarPackage carPackage);
}
