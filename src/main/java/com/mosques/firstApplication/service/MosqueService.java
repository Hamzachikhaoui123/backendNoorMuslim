
package com.mosques.firstApplication.service;

import com.mosques.firstApplication.dto.MosqueResponse;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@Service
public class MosqueService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // Serveurs Overpass de secours
    private final List<String> overpassServers = List.of(
            "https://ovp.dresel.systems/api-af/interpreter",
            "https://overpass.private.coffee/api/interpreter",
            "https://overpass-api.de/api/interpreter"
    );

    public MosqueService(
            RestTemplate restTemplate,
            ObjectMapper objectMapper
    ) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public List<MosqueResponse> findNearbyMosques(
            double latitude,
            double longitude,
            int radius
    ) {

        // 1. Construire la requête Overpass
        String query = String.format(
                Locale.US,
                """
                [out:json][timeout:25];
                (
                  nwr(around:%d,%.6f,%.6f)["amenity"="place_of_worship"]["religion"="muslim"];
                  nwr(around:%d,%.6f,%.6f)["building"="mosque"];
                );
                out center tags;
                """,
                radius,
                latitude,
                longitude,
                radius,
                latitude,
                longitude
        );

        System.out.println("========== OVERPASS QUERY ==========");
        System.out.println(query);
        System.out.println("=====================================");

        String response = null;

        // 2. Tester les différents serveurs
        for (String server : overpassServers) {

            for (int attempt = 1; attempt <= 2; attempt++) {

                try {

                    System.out.println(
                            "Overpass : " + server
                                    + " | Tentative : " + attempt
                    );

                    String candidate = executeQuery(server, query);

                    if (candidate == null || candidate.isBlank()) {
                        throw new IllegalStateException(
                                "Réponse vide du serveur"
                        );
                    }

                    // 3. Vérifier que la réponse est un JSON valide
                    JsonNode check = objectMapper.readTree(candidate);

                    if (!check.path("elements").isArray()) {
                        throw new IllegalStateException(
                                "JSON invalide : elements absent"
                        );
                    }

                    response = candidate;

                    System.out.println(
                            "OVERPASS SUCCESS : " + server
                    );

                    break;

                } catch (Exception e) {

                    System.err.println(
                            "OVERPASS ERROR : " + server
                                    + " | Tentative : " + attempt
                                    + " | " + e.getMessage()
                    );

                    // Délai progressif avant une nouvelle tentative
                    if (attempt < 2) {

                        try {
                            Thread.sleep(2000L * attempt);

                        } catch (InterruptedException ex) {

                            Thread.currentThread().interrupt();

                            throw new ResponseStatusException(
                                    SERVICE_UNAVAILABLE,
                                    "Recherche interrompue"
                            );
                        }
                    }
                }
            }

            if (response != null) {
                break;
            }
        }

        // 4. Aucun serveur disponible
        if (response == null) {

            throw new ResponseStatusException(
                    SERVICE_UNAVAILABLE,
                    "Les serveurs OpenStreetMap sont temporairement indisponibles. Réessayez plus tard."
            );
        }

        // 5. Convertir le JSON en objets Java
        try {

            JsonNode root = objectMapper.readTree(response);
            JsonNode elements = root.path("elements");

            List<MosqueResponse> mosques = new ArrayList<>();

            for (JsonNode element : elements) {

                JsonNode tags = element.path("tags");

                double mosqueLat;
                double mosqueLon;

                // Coordonnées d'un node
                if (element.hasNonNull("lat")
                        && element.hasNonNull("lon")) {

                    mosqueLat = element.path("lat").asDouble();
                    mosqueLon = element.path("lon").asDouble();

                }
                // Coordonnées d'un way ou relation
                else if (element.has("center")
                        && element.path("center").hasNonNull("lat")
                        && element.path("center").hasNonNull("lon")) {

                    mosqueLat = element.path("center")
                            .path("lat").asDouble();

                    mosqueLon = element.path("center")
                            .path("lon").asDouble();

                } else {
                    continue;
                }

                // Nom de la mosquée
                String name = tags.path("name").asText("");

                if (name.isBlank()) {
                    name = tags.path("name:fr").asText("");
                }

                if (name.isBlank()) {
                    name = tags.path("name:ar").asText("");
                }

                if (name.isBlank()) {
                    name = tags.path("name:en").asText("");
                }

                if (name.isBlank()) {
                    name = "Mosquée sans nom";
                }

                // Adresse
                String address = tags.path("addr:full").asText("");

                if (address.isBlank()) {
                    address = tags.path("addr:street").asText("");
                }

                if (address.isBlank()) {
                    address = tags.path("addr:city").asText("");
                }

                // Type
                String type = tags.path("building").asText(
                        tags.path("amenity").asText("mosque")
                );

                // Distance réelle en mètres
                double distance = calculateDistance(
                        latitude,
                        longitude,
                        mosqueLat,
                        mosqueLon
                );

                // Ajouter la mosquée
                mosques.add(new MosqueResponse(
                        element.path("id").asLong(),
                        name,
                        type,
                        mosqueLat,
                        mosqueLon,
                        address,
                        Math.round(distance)
                ));
            }

            // Trier les résultats du plus proche au plus éloigné
            return mosques.stream()
                    .sorted(Comparator.comparingDouble(
                            MosqueResponse::distanceMeters
                    ))
                    .toList();

        } catch (Exception e) {

            System.err.println(
                    "Erreur traitement JSON : " + e.getMessage()
            );

            throw new ResponseStatusException(
                    BAD_GATEWAY,
                    "Impossible de traiter la réponse OpenStreetMap",
                    e
            );
        }
    }

    // 6. Appel HTTP POST
    private String executeQuery(
            String server,
            String query
    ) {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_FORM_URLENCODED
        );

        headers.setAccept(
                List.of(MediaType.APPLICATION_JSON)
        );

        headers.set(
                "User-Agent",
                "NoorMuslimApp/1.0"
        );

        MultiValueMap<String, String> body =
                new LinkedMultiValueMap<>();

        body.add("data", query);

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);

        return restTemplate.postForObject(
                server,
                request,
                String.class
        );
    }

    // 7. Calcul de distance avec Haversine
    private double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2
    ) {

        final double EARTH_RADIUS = 6371000;

        double latDistance =
                Math.toRadians(lat2 - lat1);

        double lonDistance =
                Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(latDistance / 2)
                        * Math.sin(latDistance / 2)
                        + Math.cos(Math.toRadians(lat1))
                        * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lonDistance / 2)
                        * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return EARTH_RADIUS * c;
    }
}
