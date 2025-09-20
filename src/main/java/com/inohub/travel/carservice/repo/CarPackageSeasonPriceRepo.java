package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageCarType;
import com.inohub.travel.carservice.entity.CarPackageSeasonPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarPackageSeasonPriceRepo extends JpaRepository<CarPackageSeasonPrice, Long> {
    List<CarPackageSeasonPrice> findAllByCarPackageCarTypeAndIsActiveTrue(CarPackageCarType carPackageCarType);

    void deleteAllByCarPackageCarTypeIn(List<CarPackageCarType> carPackageCarTypes);

    List<CarPackageSeasonPrice> findAllByCarPackageCarType(CarPackageCarType carPackageCarType);

    void deleteAllByCarPackageCarType(CarPackageCarType carPackageCarType);

    List<CarPackageSeasonPrice> findByCarPackageCarTypeAndValidToIsNull(CarPackageCarType carPackageCarType);

}
