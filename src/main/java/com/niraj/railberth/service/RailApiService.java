package com.niraj.railberth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class RailApiService {

    private final String apiKey;
    private final boolean mock;
    private final RestClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public RailApiService(
            @Value("${rail.api.key}") String apiKey,
            @Value("${rail.api.mock}") boolean mock,
            @Value("${rail.api.base-url}") String baseUrl) {
        this.apiKey = apiKey;
        this.mock = mock;
        this.client = RestClient.create(baseUrl);
    }

    // सिर्फ true या false कैश होता है, पूरा JSON नहीं।
    @Cacheable("availability")
    public boolean isAvailable(String train, String from, String to, String date, String cls) {
        if (mock) {
            return mockAvailable(from, to);
        }
        String body = client.get()
                .uri(u -> u.path("/v1/availability/seats")
                        .queryParam("train", train)
                        .queryParam("from", from)
                        .queryParam("to", to)
                        .queryParam("date", date)
                        .queryParam("class", cls)
                        .build())
                .header("X-API-Key", apiKey)
                .retrieve()
                .body(String.class);
        return parseAvailable(body);
    }

    private boolean parseAvailable(String body) {
        try {
            JsonNode root = mapper.readTree(body);
            // यह फ़ील्ड का नाम अंदाज़ा है, डॉक्स से मिला लो।
            String status = root.path("status").asText("");
            return status.toUpperCase().startsWith("AVAILABLE");
        } catch (Exception e) {
            return false;
        }
    }

    // mock नियम: पूरा रूट खाली नहीं, पर NDLS से CNB और CNB से PNBE खाली।
    private boolean mockAvailable(String from, String to) {
        if (from.equals("NDLS") && to.equals("PNBE")) return false;
        if (from.equals("NDLS") && to.equals("CNB")) return true;
        if (from.equals("CNB") && to.equals("PNBE")) return true;
        if (from.equals("CNB") && to.equals("DDU")) return true;
        if (from.equals("DDU") && to.equals("PNBE")) return true;
        return false;
    }

    public List<String> getMajorStations(String train) {
        // डेमो के लिए हार्डकोड। बाद में एपीआई से रूट लाना।
        return List.of("NDLS", "CNB", "PRYJ", "DDU", "PNBE");
    }
}