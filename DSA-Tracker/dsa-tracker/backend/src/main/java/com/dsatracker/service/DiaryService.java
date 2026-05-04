package com.dsatracker.service;

import com.dsatracker.dto.Dtos.*;
import com.dsatracker.entity.DiaryEntry;
import com.dsatracker.entity.User;
import com.dsatracker.repository.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DiaryService {

    private final DiaryEntryRepository diaryRepository;
    private final UserRepository userRepository;

    public List<DiaryEntryResponse> getAllEntries(String userEmail) {
        User user = findUser(userEmail);
        return diaryRepository.findByUserOrderByEntryDateDesc(user)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public DiaryEntryResponse createEntry(DiaryEntryRequest request, String userEmail) {
        User user = findUser(userEmail);
        DiaryEntry entry = DiaryEntry.builder()
                .user(user)
                .entryDate(request.getEntryDate())
                .title(request.getTitle())
                .content(request.getContent())
                .tags(request.getTags())
                .mood(request.getMood())
                .problemsSolvedToday(request.getProblemsSolvedToday())
                .studyTimeMinutes(request.getStudyTimeMinutes())
                .focus(request.getFocus() != null ? DiaryEntry.StudyFocus.valueOf(request.getFocus()) : null)
                .build();
        return toResponse(diaryRepository.save(entry));
    }

    @Transactional
    public DiaryEntryResponse updateEntry(Long id, DiaryEntryRequest request, String userEmail) {
        User user = findUser(userEmail);
        DiaryEntry entry = diaryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Entry not found"));
        if (!entry.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Not authorized");
        }
        entry.setTitle(request.getTitle());
        entry.setContent(request.getContent());
        entry.setTags(request.getTags());
        entry.setMood(request.getMood());
        entry.setProblemsSolvedToday(request.getProblemsSolvedToday());
        entry.setStudyTimeMinutes(request.getStudyTimeMinutes());
        if (request.getFocus() != null) entry.setFocus(DiaryEntry.StudyFocus.valueOf(request.getFocus()));
        return toResponse(diaryRepository.save(entry));
    }

    public void deleteEntry(Long id, String userEmail) {
        User user = findUser(userEmail);
        DiaryEntry entry = diaryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Entry not found"));
        if (!entry.getUser().getId().equals(user.getId())) throw new IllegalArgumentException("Not authorized");
        diaryRepository.delete(entry);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private DiaryEntryResponse toResponse(DiaryEntry e) {
        return DiaryEntryResponse.builder()
                .id(e.getId())
                .entryDate(e.getEntryDate())
                .title(e.getTitle())
                .content(e.getContent())
                .tags(e.getTags())
                .mood(e.getMood())
                .problemsSolvedToday(e.getProblemsSolvedToday())
                .studyTimeMinutes(e.getStudyTimeMinutes())
                .focus(e.getFocus() != null ? e.getFocus().name() : null)
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
