package com.inohub.travel.tourpackageservice.repo;

import com.inohub.travel.tourpackageservice.entity.TourPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TourPackageRepo extends JpaRepository<TourPackage, Long> {
}
