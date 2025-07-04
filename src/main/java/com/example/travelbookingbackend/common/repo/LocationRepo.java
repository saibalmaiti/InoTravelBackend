package com.example.travelbookingbackend.common.repo;

import com.example.travelbookingbackend.common.entity.Location;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LocationRepo extends JpaRepository<Location, Long> {
    Optional<Location> findByStateAndDistrictAndCityAndAreaAndPincode(String state, String district, String city, String area, String pincode);
}
