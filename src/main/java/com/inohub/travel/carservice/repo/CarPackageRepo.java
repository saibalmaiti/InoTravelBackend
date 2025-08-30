package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.dto.CarPackageSearchResponse;
import com.inohub.travel.carservice.entity.CarPackage;
import com.inohub.travel.carservice.entity.CarType;
import com.inohub.travel.common.entity.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarPackageRepo extends JpaRepository<CarPackage, Long> {
    List<CarPackage> findAllByDestinationInAndIsActiveTrue(List<Destination> destinations);

    @Query("""
    SELECT new com.inohub.travel.carservice.dto.CarPackageSearchResponse(
        cp.id,
        cp.title,
        cp.description,
        cp.durationDays,
        cp.thumbnailUrl,
        MIN(sp.price)
    )
    FROM CarPackageCarType cpct
    JOIN cpct.carPackage cp
    JOIN cpct.carType ct
    JOIN CarPackageSeasonPrice sp ON sp.carPackageCarType = cpct
    WHERE cp.isActive = true
      AND ct.isAvailable = true
      AND sp.isActive = true
      AND cp.destination IN :destinations
      AND sp.startMonth <= :month
      AND sp.endMonth >= :month
      AND (:durationDays IS NULL OR cp.durationDays = :durationDays)
      AND (:carTypes IS NULL OR ct.carType IN :carTypes)
    GROUP BY cp.id, cp.title, cp.description, cp.durationDays, cp.thumbnailUrl
    ORDER BY MIN(sp.price) ASC
""")
    List<CarPackageSearchResponse> searchCarPackages(
            @Param("destinations") List<Destination> destinations,
            @Param("month") Integer month,
            @Param("durationDays") Integer durationDays,
            @Param("carTypes") List<CarType> carTypes
    );

}
