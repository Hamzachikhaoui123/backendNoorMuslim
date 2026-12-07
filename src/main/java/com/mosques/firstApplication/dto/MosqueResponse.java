package com.mosques.firstApplication.dto;

public record MosqueResponse(
        Long id,
        String name,
        String type,
        double latitude,
        double longitude,
        String address,
        double distanceMeters
) {
}