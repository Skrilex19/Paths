package service;

import model.Report;
import model.User;
import model.Vote;
import org.springframework.stereotype.Service;
import repository.ReportRepository;
import repository.UserRepository;
import repository.VoteRepository;

@Service
public class VoteService {
    private final VoteRepository voteRepository;
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    public VoteService(VoteRepository voteRepository, ReportRepository reportRepository, UserRepository userRepositor){
        this.reportRepository = reportRepository;
        this.userRepository = userRepositor;
        this.voteRepository = voteRepository;
    }
    public void voteOnReport(String userEmail, Long reportId, boolean isConfirmed){
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono zgłoszenia"));

        Vote vote = new Vote();
        vote.setUser(user);
        vote.setReport(report);
        vote.setIsConfirmed(isConfirmed);
        voteRepository.save(vote);
    }

}
