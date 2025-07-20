package com.example.travelbookingbackend.common.repo;

import com.example.travelbookingbackend.common.entity.Location;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LocationRepo extends JpaRepository<Location, Long> {
    Optional<Location> findByStateAndDistrictAndCityAndAreaAndPincode(String state, String district, String city, String area, String pincode);

    @Query("""
            SELECT l FROM Location l
            WHERE LOWER(l.area) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(l.city) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(l.district) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(l.state) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    List<Location> findMatchingLocations(@Param("query") String query);
}
