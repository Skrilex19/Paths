package controller;

import dto.CategoryResponse;
import dto.ReportRequest;
import dto.ReportResponse;
import org.springframework.web.bind.annotation.*;
import service.PresenceService;
import service.ReportService;
import service.VoteService;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;
    private final VoteService voteService;
    private final PresenceService presenceService;

    ReportController(ReportService reportService, VoteService voteService, PresenceService presenceService){
        this.reportService = reportService;
        this.voteService = voteService;
        this.presenceService = presenceService;
    }

    @PostMapping
    public Map<String, String> addReport(@RequestBody ReportRequest request, Principal principal){

        reportService.createReport(principal.getName(), request.description(), request.imageUrl(), request.lon(), request.lat(), request.categoryId(), request.locationName());
        return Map.of("message", "Zgloszenie zostalo dodane");
    }
    @PostMapping("/{id}/vote")
    public Map<String, String> vote(
            @PathVariable Long id,
            @RequestParam boolean isConfirmed,
            @RequestParam double lon,
            @RequestParam double lat,
            Principal principal
    ) {
        try {
            voteService.voteOnReport(principal.getName(), id, isConfirmed, lon, lat);
            return Map.of("message", "Głos został zapisany pomyślnie");
        } catch (IllegalStateException | IllegalArgumentException e){
            return Map.of("message", e.getMessage());
        }


    }

    @GetMapping("/nearby")
    public List<ReportResponse> getReportsInRadius(@RequestParam double lon, @RequestParam double lat, @RequestParam(defaultValue = "3000") double radius, Principal principal){
        if (principal != null){
            presenceService.updatePresence(principal.getName(), lon, lat);
        }
        return reportService.getReportsInRadius(lon,lat,radius).stream()
                .map(report -> new ReportResponse(
                        report.getId(),
                        report.getDescription(),
                        report.getImageUrl(),
                        report.getLocation().getX(),
                        report.getLocation().getY(),
                        report.getCategory().getName(),
                        report.getUser().getNickname(),
                        report.getCategory().getRadius(),
                        reportService.getConfirmationsCount(report),
                        reportService.getDenialsCount(report),
                        report.getCreatedAt() != null ? report.getCreatedAt().toString() : "",
                        report.getExpiresAt() != null ? report.getExpiresAt().toString() : "",
                        report.getLocationName()
                ))
                .toList();
    }
    @GetMapping("/categories")
    public List<CategoryResponse> getCategories(){
        return reportService.getAllCategories().stream()
                .map(category -> new CategoryResponse(
                        category.getId(),
                        category.getName(),
                        category.getDescription()
                ))
                .toList();
    }
    @GetMapping("/resolve-location")
    public Map<String, String> resolveLocation(@RequestParam double lon, @RequestParam double lat){
        String name = reportService.resolveLocationName(lon,lat);
        return Map.of("locationName", name != null ? name : "");
    }
    @GetMapping("/nearby-users")
    public Map<String, Integer> getNearbyActiveUsers(
            @RequestParam double lon,
            @RequestParam double lat,
            @RequestParam(defaultValue = "10000") double radius,
            Principal principal
    ){
        if (principal != null){
            presenceService.updatePresence(principal.getName(), lon,lat);
        }
        int count = presenceService.countNearbyActiveUsers(lon,lat,radius);
        return Map.of(
                "activeUsers", count,
                "radiusKm", (int) (radius / 1000)
        );
    }
    @GetMapping("/bbox")
    public List<ReportResponse> getReportsInBoundingBox(@RequestParam double minLon, @RequestParam double minLat, @RequestParam double maxLon, @RequestParam double maxLat){
        return reportService.getReportsInBoundingBox(minLon, minLat, maxLon, maxLat).stream()
                .map(report -> new ReportResponse(
                        report.getId(),
                        report.getDescription(),
                        report.getImageUrl(),
                        report.getLocation().getX(),
                        report.getLocation().getY(),
                        report.getCategory().getName(),
                        report.getUser().getNickname(),
                        report.getCategory().getRadius(),
                        reportService.getConfirmationsCount(report),
                        reportService.getDenialsCount(report),
                        report.getCreatedAt() != null ? report.getCreatedAt().toString() : "",
                        report.getExpiresAt() != null ? report.getExpiresAt().toString() : "",
                        report.getLocationName()
                ))
                .toList();
    }

    @GetMapping("/my")
    public List<ReportResponse> getMyReports(Principal principal){
        return reportService.getUserReports(principal.getName()).stream()
                .map( report ->  new ReportResponse(
                        report.getId(),
                        report.getDescription(),
                        report.getImageUrl(),
                        report.getLocation().getX(),
                        report.getLocation().getY(),
                        report.getCategory().getName(),
                        report.getUser().getNickname(),
                        report.getCategory().getRadius(),
                        reportService.getConfirmationsCount(report),
                        reportService.getDenialsCount(report),
                        report.getCreatedAt() != null ? report.getCreatedAt().toString() : "",
                        report.getExpiresAt() != null ? report.getExpiresAt().toString() : "",
                        report.getLocationName()
                ))
                .toList();
    }
    @GetMapping("/all")
    public List<ReportResponse> getAllReports(Principal principal){
        return reportService.getAllActiveReports(principal.getName()).stream()
                .map(report -> new ReportResponse(
                        report.getId(),
                        report.getDescription(),
                        report.getImageUrl(),
                        report.getLocation().getX(),
                        report.getLocation().getY(),
                        report.getCategory().getName(),
                        report.getUser().getNickname(),
                        report.getCategory().getRadius(),
                        reportService.getConfirmationsCount(report),
                        reportService.getDenialsCount(report),
                        report.getCreatedAt() != null ? report.getCreatedAt().toString() : "",
                        report.getExpiresAt() != null ? report.getExpiresAt().toString() : "",
                        report.getLocationName()
                ))
                .toList();
    }

    @DeleteMapping("/{id}")
    public Map<String,String> deleteReport(@PathVariable Long id, Principal principal){
        reportService.deleteReport(id, principal.getName());
        return Map.of("message", "Zgłoszenie zostało usunięte");
    }

    @PutMapping("/{id}")
    public Map<String, String> updateReport(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Principal principal
    )
    {
        String newDescription = body.getOrDefault("description", "");
        reportService.updateReportDescription(id, principal.getName(), newDescription);
        return Map.of("message", "Opis zgłoszenia został zaktualizowany");
    }


}
