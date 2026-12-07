package com.mosques.firstApplication.controller;

import com.mosques.firstApplication.dto.MosqueResponse;
import com.mosques.firstApplication.service.MosqueCacheService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mosques")
@Validated
@CrossOrigin(origins = "*")
public class MosqueController {

    private final MosqueCacheService mosqueCacheService;

    public MosqueController(MosqueCacheService mosqueCacheService) {
        this.mosqueCacheService = mosqueCacheService;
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
}