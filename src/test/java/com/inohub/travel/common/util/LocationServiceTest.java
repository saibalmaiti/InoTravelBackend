package com.inohub.travel.common.util;

import com.inohub.travel.common.entity.Location;
import com.inohub.travel.common.repo.LocationRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    @Mock
    private LocationRepo locationRepo;

    @InjectMocks
    private LocationService locationService;

    private Location testLocation1;
    private Location testLocation2;
    private Location testLocation3;

    @BeforeEach
    void setUp() {
        // Setup test locations
        testLocation1 = new Location();
        testLocation1.setId(1L);
        testLocation1.setState("Test State 1");
        testLocation1.setDistrict("Test District 1");
        testLocation1.setCity("Test City 1");
        testLocation1.setArea("Test Area 1");
        testLocation1.setPincode("123456");

        testLocation2 = new Location();
        testLocation2.setId(2L);
        testLocation2.setState("Test State 2");
        testLocation2.setDistrict("Test District 2");
        testLocation2.setCity("Test City 2");
        testLocation2.setArea("Test Area 2");
        testLocation2.setPincode("654321");

        testLocation3 = new Location();
        testLocation3.setId(3L);
        testLocation3.setState("Test State 3");
        testLocation3.setDistrict("Test District 3");
        testLocation3.setCity("Test City 3");
        testLocation3.setArea("Test Area 3");
        testLocation3.setPincode("789012");
    }

    @Test
    void getAllArea_Success() {
        // Arrange
        List<Location> locations = Arrays.asList(testLocation1, testLocation2, testLocation3);
        when(locationRepo.findAll()).thenReturn(locations);

        // Act
        List<String> result = locationService.getAllArea();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("Test Area 1", result.get(0));
        assertEquals("Test Area 2", result.get(1));
        assertEquals("Test Area 3", result.get(2));
        
        verify(locationRepo).findAll();
        verifyNoMoreInteractions(locationRepo);
    }

    @Test
    void getAllArea_EmptyList() {
        // Arrange
        when(locationRepo.findAll()).thenReturn(Arrays.asList());

        // Act
        List<String> result = locationService.getAllArea();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(locationRepo).findAll();
        verifyNoMoreInteractions(locationRepo);
    }

    @Test
    void getAllArea_SingleLocation() {
        // Arrange
        List<Location> locations = Arrays.asList(testLocation1);
        when(locationRepo.findAll()).thenReturn(locations);

        // Act
        List<String> result = locationService.getAllArea();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Area 1", result.get(0));
        
        verify(locationRepo).findAll();
        verifyNoMoreInteractions(locationRepo);
    }

    @Test
    void getAllArea_NullAreaHandling() {
        // Arrange
        testLocation1.setArea(null);
        List<Location> locations = Arrays.asList(testLocation1, testLocation2);
        when(locationRepo.findAll()).thenReturn(locations);

        // Act
        List<String> result = locationService.getAllArea();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertNull(result.get(0)); // null area should be preserved
        assertEquals("Test Area 2", result.get(1));
        
        verify(locationRepo).findAll();
        verifyNoMoreInteractions(locationRepo);
    }

    @Test
    void getAllArea_RepositoryException() {
        // Arrange
        when(locationRepo.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            locationService.getAllArea();
        });
        
        verify(locationRepo).findAll();
        verifyNoMoreInteractions(locationRepo);
    }
} 