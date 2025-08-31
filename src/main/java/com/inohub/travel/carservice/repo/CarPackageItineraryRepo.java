package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackage;
import com.inohub.travel.carservice.entity.CarPackageItinerary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarPackageItineraryRepo extends JpaRepository<CarPackageItinerary, Long> {
    List<CarPackageItinerary> findAllByCarPackage(CarPackage carPackage);

    void deleteAllByCarPackage(CarPackage carPackage);
}
