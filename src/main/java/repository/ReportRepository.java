package repository;

import model.Report;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long>{
    @Query(value = "SELECT * FROM reports WHERE ST_DWithin(location\\:\\:geography, ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)\\:\\:geography, :radiusInMeters)", nativeQuery = true)
    List<Report> findReportsWithinRadius(@Param("lon") double lon, @Param("lat") double lat, @Param("radiusInMeters") double radiusInMeters);

    @Query(value = "SELECT * FROM reports WHERE ST_Within(location, ST_MakeEnvelope(:minLon,:minLat,:maxLon,:maxLat, 4326))", nativeQuery = true)
    List<Report> findReportsInBoundingBox(@Param("minLon") double minLon, @Param("minLat") double minLat, @Param("maxLon") double maxLon, @Param("maxLat") double maxLat);

    List<Report> findByUserEmailOrderByCreatedAtDesc(String email);
}
