package com.mosques.firstApplication.controller;

import com.mosques.firstApplication.dto.MosqueResponse;
import com.mosques.firstApplication.dto.MosqueRouteResponse;
import com.mosques.firstApplication.service.MosqueCacheService;
import com.mosques.firstApplication.service.MosqueRouteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import com.mosques.firstApplication.dto.MosqueRouteRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mosques")
@Validated
@CrossOrigin(origins = "*")
public class MosqueController {

    private final MosqueCacheService mosqueCacheService;
    private final MosqueRouteService mosqueRouteService;
    public MosqueController(MosqueCacheService mosqueCacheService, MosqueRouteService mosqueRouteService) {
        this.mosqueCacheService = mosqueCacheService;
        this.mosqueRouteService = mosqueRouteService;
    }

    @GetMapping("/nearby")
    public List<MosqueResponse> getNearbyMosques(

            @RequestParam
            @Min(-90) @Max(90)
            double latitude,

            @RequestParam
            @Min(-180) @Max(180)
            double longitude,

            @RequestParam(defaultValue = "5000")
            @Min(100) @Max(50000)
            int radius

    ) {

        return mosqueCacheService.findNearbyMosques(
                latitude,
                longitude,
                radius
        );



    }
    @PostMapping("/route")
    public MosqueRouteResponse getRoute(
            @Valid @RequestBody MosqueRouteRequest request
    ) {
        return mosqueRouteService.calculateRoute(request);
    }

}