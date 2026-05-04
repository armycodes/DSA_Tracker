package com.dsatracker.repository;

import com.dsatracker.entity.DiaryEntry;
import com.dsatracker.entity.Problem;
import com.dsatracker.entity.User;
import com.dsatracker.entity.UserProgress;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}

@Repository
interface ProblemRepository extends JpaRepository<Problem, Long> {

    @Query("SELECT DISTINCT p FROM Problem p " +
           "LEFT JOIN p.companies c " +
           "LEFT JOIN p.topics t " +
           "WHERE (:company IS NULL OR c = :company) " +
           "AND (:difficulty IS NULL OR UPPER(p.difficulty) = UPPER(:difficulty)) " +
           "AND (:topic IS NULL OR t = :topic) " +
           "AND (:frequencyTag IS NULL OR p.frequencyTag = :frequencyTag) " +
           "AND (:search IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY p.frequency DESC")
    Page<Problem> findWithFilters(
            @Param("company") String company,
            @Param("difficulty") String difficulty,
            @Param("topic") String topic,
            @Param("frequencyTag") String frequencyTag,
            @Param("search") String search,
            Pageable pageable);

    @Query("SELECT DISTINCT c FROM Problem p JOIN p.companies c ORDER BY c")
    List<String> findAllDistinctCompanies();

    @Query("SELECT DISTINCT t FROM Problem p JOIN p.topics t ORDER BY t")
    List<String> findAllDistinctTopics();
}

@Repository
interface UserProgressRepository extends JpaRepository<UserProgress, Long> {
    Optional<UserProgress> findByUserAndProblem(User user, Problem problem);

    @Query("SELECT up FROM UserProgress up WHERE up.user = :user AND up.problem.id = :problemId")
    Optional<UserProgress> findByUserAndProblemId(@Param("user") User user, @Param("problemId") Long problemId);

    List<UserProgress> findByUser(User user);

    @Query("SELECT up FROM UserProgress up WHERE up.user = :user AND up.bookmarked = true")
    List<UserProgress> findBookmarkedByUser(@Param("user") User user);

    @Query("SELECT up FROM UserProgress up WHERE up.user = :user AND up.revisit = true")
    List<UserProgress> findRevisitByUser(@Param("user") User user);

    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user = :user AND up.status = 'SOLVED'")
    Integer countSolvedByUser(@Param("user") User user);

    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user = :user AND up.status = 'ATTEMPTED'")
    Integer countAttemptedByUser(@Param("user") User user);

    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user = :user " +
           "AND up.status = 'SOLVED' AND up.problem.difficulty = 'EASY'")
    Integer countSolvedEasyByUser(@Param("user") User user);

    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user = :user " +
           "AND up.status = 'SOLVED' AND up.problem.difficulty = 'MEDIUM'")
    Integer countSolvedMediumByUser(@Param("user") User user);

    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user = :user " +
           "AND up.status = 'SOLVED' AND up.problem.difficulty = 'HARD'")
    Integer countSolvedHardByUser(@Param("user") User user);

    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user = :user AND up.bookmarked = true")
    Integer countBookmarkedByUser(@Param("user") User user);

    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user = :user AND up.revisit = true")
    Integer countRevisitByUser(@Param("user") User user);
}

@Repository
interface DiaryEntryRepository extends JpaRepository<DiaryEntry, Long> {
    List<DiaryEntry> findByUserOrderByEntryDateDesc(User user);
    Optional<DiaryEntry> findByUserAndEntryDate(User user, LocalDate entryDate);
    List<DiaryEntry> findByUserAndEntryDateBetweenOrderByEntryDateDesc(User user, LocalDate from, LocalDate to);
}
