package controller;

import dto.CreateThreadRequest;
import dto.ForumMessageResponse;
import dto.ForumThreadResponse;
import model.ForumThread;
import org.springframework.web.bind.annotation.*;
import service.ForumService;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/forum")
public class ForumController {

    private final ForumService forumService;

    public ForumController(ForumService forumService){
        this.forumService = forumService;
    }

    @GetMapping("/threads")
    public List<ForumThreadResponse> getThreads(@RequestParam(required = false) Long reportId){
        return forumService.getThreads(reportId);
    }

    @PostMapping("/threads")
    public ForumThreadResponse createThread(@RequestBody CreateThreadRequest request, Principal principal){
        return forumService.createThread(
                principal.getName(),
                request.title(),
                request.content(),
                request.reportId()
        );
    }
    @DeleteMapping("/threads/{id}")
    public Map<String,String> deleteThread(@PathVariable Long id, Principal principal){
        forumService.deleteThread(id, principal.getName());
        return Map.of("message", "Wątek został usunięty");
    }

    @GetMapping("/threads/{id}/messages")
    public List<ForumMessageResponse> getMessages(@PathVariable Long id){
        return forumService.getMessagesForThread(id);
    }

    @PostMapping("/threads/{id}/messages")
    public ForumMessageResponse addMessage(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Principal principal
    ){
        String content = body.getOrDefault("content", "");
        return forumService.addMessage(principal.getName(), id, content);
    }

    @DeleteMapping("/messages/{id}")
    public Map<String, String> deleteMessage(@PathVariable Long id, Principal principal){
        forumService.deleteMessage(id, principal.getName());
        return Map.of("message", "Odpowiedź została usunięta");
    }
}
