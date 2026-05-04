package com.dsatracker.service;

import com.dsatracker.dto.Dtos.*;
import com.dsatracker.entity.Problem;
import com.dsatracker.entity.User;
import com.dsatracker.entity.UserProgress;
import com.dsatracker.repository.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final UserProgressRepository progressRepository;

    public Page<ProblemResponse> getProblems(ProblemFilterRequest filter, String userEmail) {
        User user = userEmail != null ? userRepository.findByEmail(userEmail).orElse(null) : null;
        PageRequest pageable = PageRequest.of(filter.getPage(), filter.getSize());

        Page<Problem> problems = problemRepository.findWithFilters(
                filter.getCompany(),
                filter.getDifficulty(),
                filter.getTopic(),
                filter.getFrequencyTag(),
                filter.getSearch(),
                pageable
        );

        return problems.map(p -> toResponseWithProgress(p, user));
    }

    public ProblemResponse getProblem(Long id, String userEmail) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found"));
        User user = userEmail != null ? userRepository.findByEmail(userEmail).orElse(null) : null;
        return toResponseWithProgress(problem, user);
    }

    public List<String> getAllCompanies() {
        return problemRepository.findAllDistinctCompanies();
    }

    public List<String> getAllTopics() {
        return problemRepository.findAllDistinctTopics();
    }

    @Transactional
    public ProgressResponse updateProgress(ProgressUpdateRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        Problem problem = problemRepository.findById(request.getProblemId())
                .orElseThrow(() -> new IllegalArgumentException("Problem not found"));

        UserProgress progress = progressRepository.findByUserAndProblem(user, problem)
                .orElseGet(() -> UserProgress.builder().user(user).problem(problem).build());

        String prevStatus = progress.getStatus() != null ? progress.getStatus().name() : "NOT_STARTED";

        if (request.getStatus() != null) {
            progress.setStatus(UserProgress.Status.valueOf(request.getStatus()));
        }
        if (request.getBookmarked() != null) progress.setBookmarked(request.getBookmarked());
        if (request.getRevisit() != null) progress.setRevisit(request.getRevisit());
        if (request.getNotes() != null) progress.setNotes(request.getNotes());
        if (request.getSolutionApproach() != null) progress.setSolutionApproach(request.getSolutionApproach());
        if (request.getTimeTakenMinutes() != null) progress.setTimeTakenMinutes(request.getTimeTakenMinutes());

        if ("SOLVED".equals(request.getStatus()) && !"SOLVED".equals(prevStatus)) {
            progress.setAttemptsCount((progress.getAttemptsCount() == null ? 0 : progress.getAttemptsCount()) + 1);
            updateStreak(user);
            updateUserCounts(user, problem);
        } else if ("ATTEMPTED".equals(request.getStatus()) && "NOT_STARTED".equals(prevStatus)) {
            progress.setAttemptsCount((progress.getAttemptsCount() == null ? 0 : progress.getAttemptsCount()) + 1);
        }

        progress = progressRepository.save(progress);
        userRepository.save(user);

        return toProgressResponse(progress);
    }

    private void updateStreak(User user) {
        LocalDate today = LocalDate.now();
        if (user.getLastActivityDate() == null || user.getLastActivityDate().plusDays(1).isEqual(today)) {
            user.setCurrentStreak(user.getCurrentStreak() + 1);
        } else if (!user.getLastActivityDate().isEqual(today)) {
            user.setCurrentStreak(1);
        }
        user.setLastActivityDate(today);
        if (user.getCurrentStreak() > user.getLongestStreak()) {
            user.setLongestStreak(user.getCurrentStreak());
        }
    }

    private void updateUserCounts(User user, Problem problem) {
        user.setTotalSolved(user.getTotalSolved() + 1);
        switch (problem.getDifficulty()) {
            case EASY -> user.setEasyCount(user.getEasyCount() + 1);
            case MEDIUM -> user.setMediumCount(user.getMediumCount() + 1);
            case HARD -> user.setHardCount(user.getHardCount() + 1);
        }
    }

    public StatsResponse getUserStats(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return StatsResponse.builder()
                .totalSolved(progressRepository.countSolvedByUser(user))
                .totalAttempted(progressRepository.countAttemptedByUser(user))
                .easyCount(progressRepository.countSolvedEasyByUser(user))
                .mediumCount(progressRepository.countSolvedMediumByUser(user))
                .hardCount(progressRepository.countSolvedHardByUser(user))
                .currentStreak(user.getCurrentStreak())
                .longestStreak(user.getLongestStreak())
                .bookmarkedCount(progressRepository.countBookmarkedByUser(user))
                .revisitCount(progressRepository.countRevisitByUser(user))
                .build();
    }

    private ProblemResponse toResponseWithProgress(Problem p, User user) {
        ProblemResponse.ProblemResponseBuilder builder = ProblemResponse.builder()
                .id(p.getId())
                .title(p.getTitle())
                .leetcodeId(p.getLeetcodeId())
                .leetcodeUrl(p.getLeetcodeUrl())
                .difficulty(p.getDifficulty().name())
                .topics(p.getTopics())
                .companies(p.getCompanies())
                .frequencyTag(p.getFrequencyTag())
                .frequency(p.getFrequency())
                .acceptanceRate(p.getAcceptanceRate())
                .isPremium(p.getIsPremium());

        if (user != null) {
            Optional<UserProgress> progress = progressRepository.findByUserAndProblem(user, p);
            progress.ifPresent(pr -> {
                builder.userStatus(pr.getStatus().name())
                        .bookmarked(pr.getBookmarked())
                        .revisit(pr.getRevisit())
                        .notes(pr.getNotes());
            });
            if (progress.isEmpty()) {
                builder.userStatus("NOT_STARTED").bookmarked(false).revisit(false);
            }
        }
        return builder.build();
    }

    private ProgressResponse toProgressResponse(UserProgress p) {
        return ProgressResponse.builder()
                .id(p.getId())
                .problemId(p.getProblem().getId())
                .problemTitle(p.getProblem().getTitle())
                .status(p.getStatus().name())
                .bookmarked(p.getBookmarked())
                .revisit(p.getRevisit())
                .notes(p.getNotes())
                .attemptsCount(p.getAttemptsCount())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    static class UsernameNotFoundException extends RuntimeException {
        UsernameNotFoundException(String msg) { super(msg); }
    }
}
