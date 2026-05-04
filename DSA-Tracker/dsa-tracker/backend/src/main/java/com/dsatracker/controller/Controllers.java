package com.dsatracker.controller;

import com.dsatracker.dto.Dtos.*;
import com.dsatracker.service.AuthService;
import com.dsatracker.service.DiaryService;
import com.dsatracker.service.ProblemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ─── Auth Controller ─────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}

// ─── Problem Controller ───────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/problems")
@RequiredArgsConstructor
class ProblemController {

    private final ProblemService problemService;

    @GetMapping
    public ResponseEntity<Page<ProblemResponse>> getProblems(
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) String frequencyTag,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserDetails userDetails) {

        ProblemFilterRequest filter = new ProblemFilterRequest();
        filter.setCompany(company);
        filter.setDifficulty(difficulty);
        filter.setTopic(topic);
        filter.setFrequencyTag(frequencyTag);
        filter.setSearch(search);
        filter.setPage(page);
        filter.setSize(size);

        String email = userDetails != null ? userDetails.getUsername() : null;
        return ResponseEntity.ok(problemService.getProblems(filter, email));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProblemResponse> getProblem(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails != null ? userDetails.getUsername() : null;
        return ResponseEntity.ok(problemService.getProblem(id, email));
    }

    @GetMapping("/companies")
    public ResponseEntity<List<String>> getCompanies() {
        return ResponseEntity.ok(problemService.getAllCompanies());
    }

    @GetMapping("/topics")
    public ResponseEntity<List<String>> getTopics() {
        return ResponseEntity.ok(problemService.getAllTopics());
    }
}

// ─── Progress Controller ──────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
class ProgressController {

    private final ProblemService problemService;

    @PostMapping
    public ResponseEntity<ProgressResponse> updateProgress(
            @Valid @RequestBody ProgressUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(problemService.updateProgress(request, userDetails.getUsername()));
    }

    @GetMapping("/stats")
    public ResponseEntity<StatsResponse> getStats(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(problemService.getUserStats(userDetails.getUsername()));
    }
}

// ─── Diary Controller ─────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/diary")
@RequiredArgsConstructor
class DiaryController {

    private final DiaryService diaryService;

    @GetMapping
    public ResponseEntity<List<DiaryEntryResponse>> getEntries(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(diaryService.getAllEntries(userDetails.getUsername()));
    }

    @PostMapping
    public ResponseEntity<DiaryEntryResponse> createEntry(
            @Valid @RequestBody DiaryEntryRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(diaryService.createEntry(request, userDetails.getUsername()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DiaryEntryResponse> updateEntry(@PathVariable Long id,
            @Valid @RequestBody DiaryEntryRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(diaryService.updateEntry(id, request, userDetails.getUsername()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteEntry(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        diaryService.deleteEntry(id, userDetails.getUsername());
        return ResponseEntity.ok(Map.of("message", "Entry deleted successfully"));
    }
}
