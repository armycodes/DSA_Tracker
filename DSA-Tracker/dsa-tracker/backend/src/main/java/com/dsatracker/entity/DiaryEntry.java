package com.dsatracker.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "diary_entries")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DiaryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDate entryDate;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @ElementCollection
    @CollectionTable(name = "diary_entry_tags", joinColumns = @JoinColumn(name = "entry_id"))
    @Column(name = "tag")
    private List<String> tags;

    @Column
    private String mood; // "productive", "struggling", "great", "okay"

    @Column
    private Integer problemsSolvedToday = 0;

    @Column
    private Integer studyTimeMinutes = 0;

    @Enumerated(EnumType.STRING)
    @Column
    private StudyFocus focus;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum StudyFocus {
        ARRAYS, TREES, GRAPHS, DP, STRINGS, BACKTRACKING,
        BINARY_SEARCH, LINKED_LIST, STACK_QUEUE, HEAP, MIXED
    }
}
