package service;

import dto.CategoryResponse;
import model.Category;
import model.Report;
import model.ReportStatus;
import model.User;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import repository.CategoryRepository;
import repository.ReportRepository;
import repository.UserRepository;

import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    public ReportService(ReportRepository reportRepository, UserRepository userRepository, CategoryRepository categoryRepository){
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    public void createReport(String userEmail, String description, String imageUrl, double lon, double lat, Long categoryId){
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
        reportRepository.save(report);
    }
    public List<Report> getReportsInRadius(double lon, double lat, double radiusInMeters){
        return reportRepository.findReportsWithinRadius(lon,lat,radiusInMeters);
    }

    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }

    public List<Report> getReportsInBoundingBox(double minLon, double minLat, double maxLon, double maxLat){
        return reportRepository.findReportsInBoundingBox(minLon, minLat, maxLon, maxLat);
    }
    public List<Report> getUserReports(String userEmail){
        return reportRepository.findByUserEmailOrderByCreatedAtDesc(userEmail);
    }
}
