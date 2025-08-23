package com.inohub.travel.common.repo;

import com.inohub.travel.common.entity.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DestinationRepo extends JpaRepository<Destination, Long> {
    Optional<Destination> findByNameIgnoreCaseAndStateIgnoreCase(String name, String state);
}
