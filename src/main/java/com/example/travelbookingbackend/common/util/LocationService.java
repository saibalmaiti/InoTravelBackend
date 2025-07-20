package com.example.travelbookingbackend.common.util;

import com.example.travelbookingbackend.common.entity.Location;
import com.example.travelbookingbackend.common.repo.LocationRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LocationService {
    private final LocationRepo locationRepo;

    public List<String> getAllArea() {
        List<Location> locations = locationRepo.findAll();
        return locations.stream().map(Location::getArea).collect(Collectors.toList());
    }
}
