
package com.mosques.firstApplication.service;

import com.mosques.firstApplication.dto.MosqueRouteRequest;
import com.mosques.firstApplication.dto.MosqueRouteResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;

@Service
public class MosqueRouteService {

    private static final String OSRM_URL =
            "https://routing.openstreetmap.de/routed-foot/route/v1/driving/";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public MosqueRouteService(
            RestTemplate restTemplate,
            ObjectMapper objectMapper
    ) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public MosqueRouteResponse calculateRoute(
            MosqueRouteRequest request
    ) {
        String coordinates =
                request.originLongitude() + "," +
                        request.originLatitude() + ";" +
                        request.destinationLongitude() + "," +
                        request.destinationLatitude();

        String url = OSRM_URL + coordinates
                + "?overview=full"
                + "&geometries=geojson"
                + "&steps=false";

        try {
            String response = restTemplate.getForObject(
                    url,
                    String.class
            );

            JsonNode root = objectMapper.readTree(response);

            String code = root.path("code").asText("");

            if (!"Ok".equals(code)) {
                throw new ResponseStatusException(
                        BAD_GATEWAY,
                        "Aucun itinéraire piéton trouvé."
                );
            }

            JsonNode route = root.path("routes").path(0);

            double distance = route.path("distance").asDouble();
            double duration = route.path("duration").asDouble();

            JsonNode routeCoordinates =
                    route.path("geometry").path("coordinates");

            if (!routeCoordinates.isArray()
                    || routeCoordinates.isEmpty()) {
                throw new ResponseStatusException(
                        BAD_GATEWAY,
                        "Le tracé de l'itinéraire est indisponible."
                );
            }

            List<List<Double>> coordinatesList = new ArrayList<>();

            for (JsonNode point : routeCoordinates) {
                double longitude = point.get(0).asDouble();
                double latitude = point.get(1).asDouble();

                coordinatesList.add(
                        List.of(longitude, latitude)
                );
            }

            return new MosqueRouteResponse(
                    distance,
                    duration,
                    coordinatesList
            );

        } catch (ResponseStatusException e) {
            throw e;

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    BAD_GATEWAY,
                    "Impossible de contacter le serveur OSRM."
            );

        } catch (Exception e) {
            throw new ResponseStatusException(
                    BAD_GATEWAY,
                    "Erreur lors du traitement de l'itinéraire."
            );
        }
    }
}
