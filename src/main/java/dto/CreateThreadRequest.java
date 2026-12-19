package dto;

public record CreateThreadRequest(
        String title,
        String content,
        Long reportId
) {
}
