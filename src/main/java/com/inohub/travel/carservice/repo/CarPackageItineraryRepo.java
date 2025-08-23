package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageItinerary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarPackageItineraryRepo extends JpaRepository<CarPackageItinerary, Long> {
}
