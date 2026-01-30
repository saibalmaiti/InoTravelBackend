package com.inohub.travel.carpickupservice.repo;

import com.inohub.travel.carpickupservice.entity.PickUpCarDetails;
import com.inohub.travel.carservice.enums.CarType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PickUpCarRepo extends JpaRepository<PickUpCarDetails, Long> {
    List<PickUpCarDetails> findAllByIsAvailableIsTrueAndCarDetails_CarTypeIn(List<CarType> carDetailsCarType);
    List<PickUpCarDetails> findAllByIsAvailableIsTrueAndCarDetails_CarTypeInAndCarDetails_IsActiveIsTrue(List<CarType> carDetailsCarType);
}
