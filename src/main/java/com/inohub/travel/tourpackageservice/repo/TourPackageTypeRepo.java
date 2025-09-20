package com.inohub.travel.tourpackageservice.repo;

import com.inohub.travel.tourpackageservice.entity.TourPackageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TourPackageTypeRepo extends JpaRepository<TourPackageType, Long> {
}
