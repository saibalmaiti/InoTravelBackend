package com.inohub.travel.tourpackageservice.repo;

import com.inohub.travel.tourpackageservice.entity.TourPackage;
import com.inohub.travel.tourpackageservice.entity.TourPackageInclusion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TourPackageInclusionRepo  extends JpaRepository<TourPackageInclusion, Long> {
    void deleteAllByTourPackage(TourPackage tourPackage);
}
