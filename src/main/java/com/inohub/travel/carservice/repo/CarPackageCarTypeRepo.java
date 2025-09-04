package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackage;
import com.inohub.travel.carservice.entity.CarPackageCarType;
import com.inohub.travel.carservice.entity.CarType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarPackageCarTypeRepo extends JpaRepository<CarPackageCarType, Long> {
    List<CarPackageCarType> findAllByCarPackage(CarPackage carPackage);

    void deleteAllByCarPackage(CarPackage carPackage);

    CarPackageCarType findByCarPackageAndCarType(CarPackage carPackage, CarType carType);

    List<CarPackageCarType> findAllByCarPackageAndIsActiveTrue(CarPackage carPackage);
}
