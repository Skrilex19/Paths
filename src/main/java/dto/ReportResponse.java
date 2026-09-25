package dto;

public record ReportResponse(
        String description,
        String imageUrl,
        double lon,
        double lat,
        String categoryName
) {
}
