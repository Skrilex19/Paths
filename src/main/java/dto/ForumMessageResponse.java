package dto;

public record ForumMessageResponse(
        Long id,
        String content,
        String authorNickname,
        String createdAt
) {
}
