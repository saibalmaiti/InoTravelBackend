package com.inohub.travel.carpickupservice.repo;

import com.inohub.travel.carpickupservice.entity.PickupRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PublicCarPickUpRouteRepo extends JpaRepository<PickupRoute, Long> {
    @Query("""
        SELECT DISTINCT pr
        FROM PickupRoute pr
        JOIN pr.pickUpLocations pu
        JOIN pr.dropLocations dr
        WHERE pu.id = :pickUpLocationId
          AND dr.id = :dropLocationId
          AND pr.numberOfPeople >= :numberOfPeople
          AND pr.isActive = true
    """)
    List<PickupRoute> findAvailableRoutes(
            @Param("pickUpLocationId") Long pickUpLocationId,
            @Param("dropLocationId") Long dropLocationId,
            @Param("numberOfPeople") Integer numberOfPeople
    );
}
