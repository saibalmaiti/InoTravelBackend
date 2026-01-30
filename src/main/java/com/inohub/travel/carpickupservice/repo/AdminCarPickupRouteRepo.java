package com.inohub.travel.carpickupservice.repo;

import com.inohub.travel.carpickupservice.entity.PickupRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminCarPickupRouteRepo extends JpaRepository<PickupRoute, Long> {
}
