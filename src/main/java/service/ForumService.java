package service;

import dto.ForumMessageResponse;
import dto.ForumThreadResponse;
import model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.ForumMessageRepository;
import repository.ForumThreadRepository;
import repository.ReportRepository;
import repository.UserRepository;

import java.util.List;

@Service
public class ForumService {

    private final ForumThreadRepository forumThreadRepository;
    private final ForumMessageRepository forumMessageRepository;
    private final UserRepository userRepository;
    private final ReportRepository reportRepository;

    public ForumService(
            ForumThreadRepository forumThreadRepository,
            ForumMessageRepository forumMessageRepository,
            UserRepository userRepository,
            ReportRepository reportRepository
    ){
        this.forumThreadRepository = forumThreadRepository;
        this.forumMessageRepository = forumMessageRepository;
        this.userRepository = userRepository;
        this.reportRepository = reportRepository;
    }

    public List<ForumThreadResponse> getThreads(Long reportId){
        List<ForumThread> threads = (reportId != null)
                ? forumThreadRepository.findByReportIdOrderByCreatedAtDesc(reportId)
                : forumThreadRepository.findAllByOrderByCreatedAtDesc();

        return threads.stream()
                .map(this::toThreadResponse)
                .toList();
    }

    public ForumThreadResponse createThread(String userEmail, String title, String content, Long reportId){
        if (title == null || title.isBlank()){
            throw new IllegalArgumentException("Tytuł wątku nie może być pusty");
        }
        if (title.trim().length() > 150){
            throw new IllegalArgumentException("Tytuł wątku może miec maksymalnie 150 znaków");
        }
        if (content == null || content.isBlank()){
            throw new IllegalArgumentException("Treść wątku nie może być pusta");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        Report report = null;
        if (reportId != null){
            report = reportRepository.findById(reportId)
                    .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono powiązanego zgłoszenia"));
        }

        ForumThread thread = new ForumThread();
        thread.setTitle(title.trim());
        thread.setContent(content.trim());
        thread.setUser(user);
        thread.setReport(report);

        ForumThread saved = forumThreadRepository.save(thread);
        return toThreadResponse(saved);
    }

    public List<ForumMessageResponse> getMessagesForThread(Long threadId){
        if (!forumThreadRepository.existsById(threadId)) {
            throw new IllegalArgumentException("Nie znaleziono wątku");
        }
            return forumMessageRepository.findByThreadIdOrderByCreatedAtAsc(threadId).stream()
                    .map(this::toMessageResponse)
                    .toList();

    }

    public ForumMessageResponse addMessage(String userEmail, Long threadId, String content){
        if (content == null || content.isBlank()){
            throw new IllegalArgumentException("Treść odpowiedzi nie może być pusta");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        ForumThread thread = forumThreadRepository.findById(threadId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wątku"));

        ForumMessage message = new ForumMessage();
        message.setThread(thread);
        message.setUser(user);
        message.setContent(content.trim());

        ForumMessage saved = forumMessageRepository.save(message);
        return toMessageResponse(saved);
    }

    @Transactional
    public void deleteThread(Long threadId, String userEmail){
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        ForumThread thread = forumThreadRepository.findById(threadId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wątku"));

        boolean isOwner = thread.getUser().getEmail().equals(userEmail);
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isOwner && !isAdmin){
            throw new SecurityException("Brak uprawnień do usunięcia tego wątku");
        }

        forumMessageRepository.deleteByThreadId(threadId);
        forumThreadRepository.delete(thread);
    }

    @Transactional
    public void deleteMessage(Long messageId, String userEmail){
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        ForumMessage message = forumMessageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono odpowiedzi"));

        boolean isOwner = message.getUser().getEmail().equals(userEmail);
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isOwner && !isAdmin){
            throw new SecurityException("Brak uprawnień do usunięcia tej odpowiedzi");
        }

        forumMessageRepository.delete(message);
    }

    private ForumThreadResponse toThreadResponse(ForumThread thread){
        Report report = thread.getReport();
        Long reportId = report != null ? report.getId() : null;
        String reportCategoryName = (report != null && report.getCategory() != null)
                ? report.getCategory().getName()
                : null;
        Double reportLon = (report != null && report.getLocation() != null)
                ?report.getLocation().getX()
                : null;
        Double reportLat = (report != null && report.getLocation() != null)
                ? report.getLocation().getY()
                : null;

        String reportLocationName = report != null ? report.getLocationName() : null;

        int repliesCount = forumMessageRepository.countByThreadId(thread.getId());

        return new ForumThreadResponse(
                thread.getId(),
                thread.getTitle(),
                thread.getContent(),
                thread.getUser().getNickname(),
                thread.getCreatedAt() != null ? thread.getCreatedAt().toString() : "",
                repliesCount,
                reportId,
                reportCategoryName,
                reportLon,
                reportLat,
                reportLocationName
        );
    }
    private ForumMessageResponse toMessageResponse(ForumMessage message){
        return new ForumMessageResponse(
                message.getId(),
                message.getContent(),
                message.getUser().getNickname(),
                message.getCreatedAt() != null ? message.getCreatedAt().toString() : ""
        );
    }
}
