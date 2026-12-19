package service;

import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;

@Service
public class GeocodingService {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String resolveLocationName(double lon, double lat) {
        try {
            String url = String.format(
                    Locale.US,
                    "https://nominatim.openstreetmap.org/reverse?format=json&lat=%.6f&lon=%.6f&accept-language=pl", lat, lon);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(4))
                    .header("User-Agent", "PathsHikingApp/1.0")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return null;

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode address = root.path("address");

            String[] keys = {"peak", "mountain_pass", "tourism", "natural", "village", "town", "city",
                    "municipality", "suburb", "county"};
            for (String key : keys) {
                String val = address.path(key).asString("");
                if (!val.isBlank()) return trimToLimit(val);
            }

            String fallback = root.path("name").asString("");
            return fallback.isBlank() ? null : trimToLimit(fallback);
        } catch (Exception e) {
            return null;
        }
    }

    private String trimToLimit(String value) {
        String trimmed = value.trim();
        return trimmed.length() > 120 ? trimmed.substring(0, 120) : trimmed;
    }
}