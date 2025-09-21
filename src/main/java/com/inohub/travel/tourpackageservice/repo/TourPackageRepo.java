package com.inohub.travel.tourpackageservice.repo;

import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.tourpackageservice.dto.TourPackageSearchResponse;
import com.inohub.travel.tourpackageservice.entity.TourPackage;
import com.inohub.travel.tourpackageservice.enums.TourType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TourPackageRepo extends JpaRepository<TourPackage, Long> {
    @Query("""
    SELECT new com.inohub.travel.tourpackageservice.dto.TourPackageSearchResponse(
        tp.id,
        tp.title,
        tp.description,
        tp.durationDays,
        tp.thumbnailUrl,
        MIN(sp.price)
    )
    FROM TourPackageType tpt
    JOIN tpt.tourPackage tp
    JOIN tpt.tourPackageSeasonPrices sp
    WHERE tp.isActive = true
      AND sp.isActive = true
      AND tp.destination IN :destinations
      AND sp.startMonth <= :month
      AND sp.endMonth >= :month
      AND (:durationDays IS NULL OR tp.durationDays = :durationDays)
      AND (:tourTypes IS NULL OR tpt.tourType IN :tourTypes)
    GROUP BY tp.id, tp.title, tp.description, tp.durationDays, tp.thumbnailUrl
    ORDER BY MIN(sp.price) ASC
""")
    List<TourPackageSearchResponse> searchTourPackages(
            @Param("destinations") List<Destination> destinations,
            @Param("month") Integer month,
            @Param("durationDays") Integer durationDays,
            @Param("tourTypes") List<TourType> tourTypes
    );

}
