package com.inohub.travel.carpickupservice.repo;

import com.inohub.travel.carpickupservice.entity.PickUpDropLocations;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdminPickupLocationRepo extends JpaRepository<PickUpDropLocations, Long> {
    Optional<PickUpDropLocations> findByName(String name);
}
