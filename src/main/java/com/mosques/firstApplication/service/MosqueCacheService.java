package com.mosques.firstApplication.service;


import com.mosques.firstApplication.dto.MosqueResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MosqueCacheService {

    private final MosqueService mosqueService;

    public MosqueCacheService(MosqueService mosqueService) {
        this.mosqueService = mosqueService;
    }

    @Cacheable(
            value = "mosques",
            key = "#latitude + '_' + #longitude + '_' + #radius"
    )
    public List<MosqueResponse> findNearbyMosques(
            double latitude,
            double longitude,
            int radius
    ) {
        System.out.println("CACHE MISS : appel Overpass");

        return mosqueService.findNearbyMosques(
                latitude,
                longitude,
                radius
        );
    }
}