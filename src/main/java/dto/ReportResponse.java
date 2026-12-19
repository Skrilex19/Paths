package dto;

public record ReportResponse(
        Long id,
        String description,
        String imageUrl,
        double lon,
        double lat,
        String categoryName,
        String authorNickname,
        int radius,
        int confirmations,
        int denials,
        String createdAt,
        String expiresAt,
        String locationName
) {
}
