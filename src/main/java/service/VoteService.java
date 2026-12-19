package service;

import model.Report;
import model.ReportStatus;
import model.User;
import model.Vote;
import org.springframework.stereotype.Service;
import repository.ReportRepository;
import repository.UserRepository;
import repository.VoteRepository;

import java.time.LocalDateTime;
import java.util.List;

import static java.lang.Math.*;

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

    private double calculateDistanceMeters(double lon1, double lat1, double lon2, double lat2){
        double earthRadius = 6371000.0;
        double dLat = toRadians(lat2 - lat1);
        double dLon = toRadians(lon2 - lon1);
        double a = sin(dLat/2) * sin(dLat/2) + cos(toRadians(lat1)) * cos(toRadians(lat2)) * sin(dLon/2) * sin(dLon/2);
        double c = 2 * atan2(sqrt(a), sqrt(1-a));
        return earthRadius * c;
    }

    public void voteOnReport(String userEmail, Long reportId, boolean isConfirmed, double userLon, double userLat){
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono zgłoszenia"));

        if (report.getStatus() == ReportStatus.CLEARED || report.getStatus() == ReportStatus.EXPIRED){
            throw new IllegalArgumentException("To zgłoszenie już wygasło lub zostało usuniete");
        }

        if (report.getUser().getEmail().equals(userEmail)){
            throw new IllegalArgumentException("Nie możesz głosować na własne zgłoszenie");
        }

        var existingVoteOpt = voteRepository.findByUserAndReport(user, report);
        if (existingVoteOpt.isPresent() && existingVoteOpt.get().getIsConfirmed() == isConfirmed){
            throw new IllegalArgumentException("Już oddałeś taki głos na to zgłoszenie");
        }

        double distance = calculateDistanceMeters(userLon, userLat, report.getLocation().getX(), report.getLocation().getY());
        double maxAllowedDistance = max(1500.0, report.getCategory().getRadius() * 2.0);
        if (distance > maxAllowedDistance) {
            throw new IllegalArgumentException("Musisz być w pobliżu zagrożenia na szlaku, aby zagłosować");
        }

        List<Vote> recentVotes = voteRepository.findTop3ByReportOrderByCreatedAtDesc(report);

        Vote vote = existingVoteOpt.orElseGet(Vote::new);
        vote.setUser(user);
        vote.setReport(report);
        vote.setIsConfirmed(isConfirmed);
        voteRepository.save(vote);

        LocalDateTime now = LocalDateTime.now();
        long baseMinutes = report.getCategory().getExpirationHours() * 60L;
        LocalDateTime currentExpires = report.getExpiresAt() != null
                ? report.getExpiresAt()
                : report.getCreatedAt().plusMinutes(baseMinutes);

        boolean isChangingVote = existingVoteOpt.isPresent();

        if (isConfirmed){
            report.setStatus(ReportStatus.CONFIRMED);
            LocalDateTime maxExpires = now.plusMinutes(baseMinutes);
            long bonusMinutes = isChangingVote
                    ? (long) (baseMinutes * 0.45) + (baseMinutes / 2)
                    : (baseMinutes / 2);
            LocalDateTime boosted = currentExpires.plusMinutes(bonusMinutes);
            report.setExpiresAt(boosted.isAfter(maxExpires) ? maxExpires : boosted);
        }
        else {
            boolean previousWasNegative = recentVotes.stream()
                    .filter(v -> !v.getUser().getId().equals(user.getId()))
                    .findFirst()
                    .map(v-> !v.getIsConfirmed())
                    .orElse(false);

            long penaltyMinutes = previousWasNegative ? (long) (baseMinutes * 0.70) : (long) (baseMinutes * 0.45);
            if (isChangingVote){
                penaltyMinutes += (baseMinutes / 2);
            }
            LocalDateTime reduced = currentExpires.minusMinutes(penaltyMinutes);
            report.setExpiresAt(reduced);

            if (!reduced.isAfter(now)){
                report.setStatus(ReportStatus.CLEARED);
            }
        }
        reportRepository.save(report);
    }

}
