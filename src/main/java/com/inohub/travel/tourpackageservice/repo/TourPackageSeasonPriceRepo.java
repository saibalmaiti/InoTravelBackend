package com.inohub.travel.tourpackageservice.repo;

import com.inohub.travel.tourpackageservice.entity.TourPackageSeasonPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TourPackageSeasonPriceRepo extends JpaRepository<TourPackageSeasonPrice, Long> {
}
