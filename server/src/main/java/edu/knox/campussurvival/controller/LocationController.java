package edu.knox.campussurvival.controller;

import edu.knox.campussurvival.dto.ApiDtos.LocationDto;
import edu.knox.campussurvival.service.LocationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {
    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public List<LocationDto> locations() {
        return locationService.getLocationDtos();
    }
}
