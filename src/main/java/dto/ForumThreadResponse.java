package dto;

public record ForumThreadResponse(
        Long id,
        String title,
        String content,
        String authorNickname,
        String createdAt,
        int repliesCount,
        Long reportId,
        String reportCategoryName,
        Double reportLon,
        Double reportLat,
        String reportLocationName
) {}


