package com.mosques.firstApplication.dto;

import java.util.List;

public record MosqueRouteResponse(
        double distanceMeters,
        double durationSeconds,
        List<List<Double>> coordinates
) {}