package com.inohub.travel.common.util;

import com.inohub.travel.common.entity.Location;
import com.inohub.travel.common.repo.LocationRepo;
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
