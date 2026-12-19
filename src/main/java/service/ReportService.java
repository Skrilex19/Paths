package service;

import dto.CategoryResponse;
import model.*;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import repository.*;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final VoteRepository voteRepository;
    private final ForumThreadRepository forumThreadRepository;
    private final GeocodingService geocodingService;

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    public ReportService(ReportRepository reportRepository, UserRepository userRepository, CategoryRepository categoryRepository, VoteRepository voteRepository, ForumThreadRepository forumThreadRepository, GeocodingService geocodingService){
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.voteRepository = voteRepository;
        this.forumThreadRepository = forumThreadRepository;
        this.geocodingService = geocodingService;
    }

    public void createReport(String userEmail, String description, String imageUrl, double lon, double lat, Long categoryId, String locationName){
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono kategorii"));

        Point location = geometryFactory.createPoint(new Coordinate(lon,lat));

        Report report = new Report();
        report.setDescription(description);
        report.setLocation(location);
        report.setImageUrl(imageUrl);
        report.setStatus(ReportStatus.NEW);
        report.setUser(user);
        report.setCategory(category);
        report.setExpiresAt(LocalDateTime.now().plusHours(category.getExpirationHours()));

        String resolvedLocation = (locationName != null && !locationName.isBlank())
                ? locationName.trim()
                : geocodingService.resolveLocationName(lon,lat);
        if (resolvedLocation != null && resolvedLocation.length() > 120){
            resolvedLocation = resolvedLocation.substring(0,120);
        }
        report.setLocationName(resolvedLocation);
        reportRepository.save(report);
    }
    public String resolveLocationName(double lon, double lat){
        return geocodingService.resolveLocationName(lon,lat);
    }
    public List<Report> getReportsInRadius(double lon, double lat, double radiusInMeters){
        return filterActiveReports(reportRepository.findReportsWithinRadius(lon,lat,radiusInMeters));
    }

    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }

    public List<Report> getReportsInBoundingBox(double minLon, double minLat, double maxLon, double maxLat){
        return filterActiveReports(reportRepository.findReportsInBoundingBox(minLon, minLat, maxLon, maxLat));
    }
    public List<Report> getUserReports(String userEmail){
        return  filterActiveReports(reportRepository.findByUserEmailOrderByCreatedAtDesc(userEmail));
    }
    public List<Report> getAllActiveReports(String userEmail){
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Brak uprawnień administratora");
        }
        return filterActiveReports(reportRepository.findAll());
    }

    public int getConfirmationsCount(Report report){
        return voteRepository.countByReportAndIsConfirmedTrue(report);
    }
    public int getDenialsCount(Report report){
        return voteRepository.countByReportAndIsConfirmedFalse(report);
    }

    @Transactional
    public void deleteReport(Long reportId, String userEmail){
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono zgłosszenia"));

        boolean isOwner = report.getUser().getEmail().equals(userEmail);
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isOwner && !isAdmin){
            throw new SecurityException("Brak uprawnien do usunięcia tego zgłoszenia");
        }
        List<ForumThread> linkedThreads = forumThreadRepository.findByReportIdOrderByCreatedAtDesc(reportId);
        for (ForumThread thread : linkedThreads){
            thread.setReport(null);
            forumThreadRepository.save(thread);
        }
        voteRepository.deleteByReportId(reportId);
        reportRepository.delete(report);
    }

    public void updateReportDescription(Long reportId, String userEmail, String newDescription){
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono zgłoszenia"));

        boolean isOwner = report.getUser().getEmail().equals(userEmail);
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isOwner && !isAdmin){
            throw new SecurityException("Brak uprawnien do usunięcia tego zgłoszenia");
        }

        report.setDescription(newDescription);
        reportRepository.save(report);
    }

    private List<Report> filterActiveReports(List<Report> reports){
        LocalDateTime now = LocalDateTime.now();
        return reports.stream()
                .filter( report ->
                {
                    if (report.getStatus() != ReportStatus.NEW && report.getStatus() != ReportStatus.CONFIRMED) {
                        return false;
                    }
                    LocalDateTime expires = report.getExpiresAt() != null
                            ? report.getExpiresAt()
                            : report.getCreatedAt().plusHours(report.getCategory().getExpirationHours());
                    if (expires.isBefore(now)){
                        report.setStatus(ReportStatus.EXPIRED);
                        reportRepository.save(report);
                        return false;
                    }
                    return true;
                })
                .toList();
    }
}
