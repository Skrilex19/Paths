package controller;

import dto.CategoryResponse;
import dto.ReportRequest;
import dto.ReportResponse;
import org.springframework.web.bind.annotation.*;
import service.ReportService;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;

    ReportController(ReportService reportService){
        this.reportService = reportService;
    }

    @PostMapping
    public Map<String, String> addReport(@RequestBody ReportRequest request, Principal principal){

        reportService.createReport(principal.getName(), request.description(), request.imageUrl(), request.lon(), request.lat(), request.categoryId());
        return Map.of("message", "Zgloszenie zostalo dodane");
    }

    @GetMapping("/nearby")
    public List<ReportResponse> getReportsInRadius(@RequestParam double lon, @RequestParam double lat, @RequestParam(defaultValue = "3000") double radius){
        return reportService.getReportsInRadius(lon,lat,radius).stream()
                .map(report -> new ReportResponse(
                        report.getId(),
                        report.getDescription(),
                        report.getImageUrl(),
                        report.getLocation().getX(),
                        report.getLocation().getY(),
                        report.getCategory().getName(),
                        report.getUser().getNickname()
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

}
