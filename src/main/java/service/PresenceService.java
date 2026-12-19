package service;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PresenceService {

    private static final long ACTIVE_WINDOW_SECONDS = 15 * 60;

    private record UserPresence(double lon, double lat, Instant lastSeen){}
    private final Map<String, UserPresence> activeUsers = new ConcurrentHashMap<>();

    public void updatePresence(String email, double lon, double lat){
        if (email == null || email.isBlank()) return;
        activeUsers.put(email, new UserPresence(lon,lat,Instant.now()));
    }

    public int countNearbyActiveUsers(double lon, double lat, double radiusMeters){
        Instant cutoff = Instant.now().minusSeconds(ACTIVE_WINDOW_SECONDS);
        activeUsers.entrySet().removeIf(entry -> entry.getValue().lastSeen().isBefore(cutoff));

        int count = 0;
        for (UserPresence presence : activeUsers.values()){
            if (distanceMeters(lat, lon, presence.lat(), presence.lon()) <= radiusMeters){
                count++;
            }
        }
        return count;
    }

    private double distanceMeters(double lat1, double lon1, double lat2, double lon2){
        double r = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
