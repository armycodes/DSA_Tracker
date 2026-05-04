package com.dsatracker.dto;

import com.dsatracker.entity.UserProgress;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Dtos {

    // ── Auth ─────────────────────────────────────────────────────────────────

    @Data public static class RegisterRequest {
        @NotBlank @Size(min = 2, max = 50) private String name;
        @NotBlank @Email private String email;
        @NotBlank @Size(min = 8, max = 100) private String password;
    }

    @Data public static class LoginRequest {
        @NotBlank @Email private String email;
        @NotBlank private String password;
    }

    @Data @Builder public static class AuthResponse {
        private String token;
        private String tokenType;
        private Long userId;
        private String name;
        private String email;
        private Integer currentStreak;
        private Integer totalSolved;
    }

    // ── Problem ───────────────────────────────────────────────────────────────

    @Data @Builder public static class ProblemResponse {
        private Long id;
        private String title;
        private String leetcodeId;
        private String leetcodeUrl;
        private String difficulty;
        private List<String> topics;
        private List<String> companies;
        private String frequencyTag;
        private Integer frequency;
        private String acceptanceRate;
        private Boolean isPremium;
        // user-specific (populated when authenticated)
        private String userStatus;
        private Boolean bookmarked;
        private Boolean revisit;
        private String notes;
    }

    @Data public static class ProblemFilterRequest {
        private String company;
        private String difficulty;
        private String topic;
        private String status;
        private String frequencyTag;
        private String search;
        private Boolean bookmarked;
        private Boolean revisit;
        private int page = 0;
        private int size = 20;
    }

    // ── Progress ──────────────────────────────────────────────────────────────

    @Data public static class ProgressUpdateRequest {
        @NotNull private Long problemId;
        private String status; // NOT_STARTED | ATTEMPTED | SOLVED
        private Boolean bookmarked;
        private Boolean revisit;
        private String notes;
        private String solutionApproach;
        private Integer timeTakenMinutes;
    }

    @Data @Builder public static class ProgressResponse {
        private Long id;
        private Long problemId;
        private String problemTitle;
        private String status;
        private Boolean bookmarked;
        private Boolean revisit;
        private String notes;
        private Integer attemptsCount;
        private LocalDateTime updatedAt;
    }

    // ── Stats ─────────────────────────────────────────────────────────────────

    @Data @Builder public static class StatsResponse {
        private Integer totalSolved;
        private Integer totalAttempted;
        private Integer easyCount;
        private Integer mediumCount;
        private Integer hardCount;
        private Integer currentStreak;
        private Integer longestStreak;
        private Integer bookmarkedCount;
        private Integer revisitCount;
        private List<CompanyStats> topCompanies;
        private List<TopicStats> topTopics;
    }

    @Data @Builder public static class CompanyStats {
        private String company;
        private Integer total;
        private Integer solved;
    }

    @Data @Builder public static class TopicStats {
        private String topic;
        private Integer total;
        private Integer solved;
    }

    // ── Diary ─────────────────────────────────────────────────────────────────

    @Data public static class DiaryEntryRequest {
        @NotBlank private String title;
        @NotNull private LocalDate entryDate;
        private String content;
        private List<String> tags;
        private String mood;
        private Integer problemsSolvedToday;
        private Integer studyTimeMinutes;
        private String focus;
    }

    @Data @Builder public static class DiaryEntryResponse {
        private Long id;
        private LocalDate entryDate;
        private String title;
        private String content;
        private List<String> tags;
        private String mood;
        private Integer problemsSolvedToday;
        private Integer studyTimeMinutes;
        private String focus;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    // ── User Profile ──────────────────────────────────────────────────────────

    @Data public static class UpdateProfileRequest {
        @Size(min = 2, max = 50) private String name;
    }

    @Data public static class ChangePasswordRequest {
        @NotBlank private String currentPassword;
        @NotBlank @Size(min = 8) private String newPassword;
    }
}
