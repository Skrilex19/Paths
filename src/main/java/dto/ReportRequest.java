package dto;

import jakarta.validation.constraints.NotBlank;

public record ReportRequest(
    @NotBlank(message = "Opis nie może być pusty")
    String description,
    String imageUrl,
    double lon,
    double lat,
    Long categoryId,
    String locationName
)  {}