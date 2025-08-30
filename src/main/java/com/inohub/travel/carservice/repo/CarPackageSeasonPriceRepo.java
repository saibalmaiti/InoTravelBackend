package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageSeasonPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarPackageSeasonPriceRepo extends JpaRepository<CarPackageSeasonPrice, Long> {

}
