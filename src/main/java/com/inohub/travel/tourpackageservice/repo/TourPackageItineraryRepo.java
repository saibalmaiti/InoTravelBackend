package com.inohub.travel.tourpackageservice.repo;

import com.inohub.travel.tourpackageservice.entity.TourPackage;
import com.inohub.travel.tourpackageservice.entity.TourPackageItinerary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TourPackageItineraryRepo extends JpaRepository<TourPackageItinerary, Long> {
    void deleteAllByTourPackage(TourPackage tourPackage);
}
