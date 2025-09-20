package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface CarTypeRepo extends JpaRepository<CarType, Long> {
    Optional<CarType> findByCarTypeAndCarNameIgnoreCase(com.inohub.travel.carservice.enums.CarType carType, String carName);

    List<CarType> findAllByCarType(com.inohub.travel.carservice.enums.CarType carType);
}
