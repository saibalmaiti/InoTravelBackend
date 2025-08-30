package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackage;
import com.inohub.travel.carservice.entity.CarPackageCarType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface CarPackageCarTypeRepo extends JpaRepository<CarPackageCarType, Long> {
    List<CarPackageCarType> findAllByCarPackageIn(List<CarPackage> carPackages);
}
