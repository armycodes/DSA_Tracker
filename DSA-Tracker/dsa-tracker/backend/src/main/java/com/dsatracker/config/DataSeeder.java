package com.dsatracker.config;

import com.dsatracker.entity.Problem;
import com.dsatracker.repository.Repositories.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final ProblemRepository problemRepository;

    @Override
    public void run(String... args) {
        if (problemRepository.count() > 0) {
            log.info("Database already seeded, skipping.");
            return;
        }
        log.info("Seeding database with company-wise DSA problems...");
        seedProblems();
        log.info("Seeded {} problems", problemRepository.count());
    }

    private void seedProblems() {
        List<Problem> problems = List.of(
            // ── Arrays & Hashing ──────────────────────────────────────────────
            p("Two Sum", "1", EASY, t("Array","Hash Map"),
              c("Google","Amazon","Meta","Microsoft","Apple","Netflix","Adobe","Uber"),
              95, "Asked in last 6 months", "49.0%"),
            p("Contains Duplicate", "217", EASY, t("Array","Hash Set"),
              c("Google","Amazon","Microsoft","Bloomberg"),
              80, "Asked in last 6 months", "62.0%"),
            p("Product of Array Except Self", "238", MEDIUM, t("Array","Prefix Sum"),
              c("Google","Amazon","Meta","Microsoft","Apple","Lyft"),
              88, "Asked in last 6 months", "65.0%"),
            p("Maximum Subarray", "53", MEDIUM, t("Array","Dynamic Programming","Divide & Conquer"),
              c("Google","Amazon","Meta","Microsoft","Apple","LinkedIn"),
              90, "Asked in last 6 months", "50.0%"),
            p("3Sum", "15", MEDIUM, t("Array","Two Pointers","Sorting"),
              c("Google","Amazon","Meta","Microsoft","Adobe","TikTok"),
              85, "Asked in last 6 months", "33.0%"),
            p("Container With Most Water", "11", MEDIUM, t("Array","Two Pointers","Greedy"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              82, "Asked in last 6 months", "54.0%"),
            p("Best Time to Buy and Sell Stock", "121", EASY, t("Array","Dynamic Programming"),
              c("Google","Amazon","Meta","Microsoft","Goldman Sachs","JP Morgan"),
              92, "Asked in last 6 months", "54.0%"),
            p("Trapping Rain Water", "42", HARD, t("Array","Two Pointers","Stack","Dynamic Programming"),
              c("Google","Amazon","Meta","Microsoft","Apple","Uber"),
              78, "Asked in last year", "59.0%"),
            p("Rotate Array", "189", MEDIUM, t("Array","Math","Two Pointers"),
              c("Microsoft","Amazon","Meta","Samsung"),
              70, "Asked in last year", "39.0%"),

            // ── Hash Map / Set ────────────────────────────────────────────────
            p("Group Anagrams", "49", MEDIUM, t("Array","Hash Map","Sorting","String"),
              c("Google","Amazon","Meta","Microsoft","Bloomberg"),
              85, "Asked in last 6 months", "67.0%"),
            p("Top K Frequent Elements", "347", MEDIUM, t("Array","Hash Map","Heap","Bucket Sort"),
              c("Google","Amazon","Meta","Microsoft"),
              80, "Asked in last 6 months", "67.0%"),
            p("Valid Anagram", "242", EASY, t("Hash Table","String","Sorting"),
              c("Amazon","Google","Meta","Microsoft"),
              75, "Asked in last 6 months", "64.0%"),
            p("Longest Consecutive Sequence", "128", MEDIUM, t("Array","Hash Set","Union Find"),
              c("Google","Amazon","Meta","Apple"),
              82, "Asked in last 6 months", "46.0%"),

            // ── Sliding Window ────────────────────────────────────────────────
            p("Longest Substring Without Repeating Characters", "3", MEDIUM, t("Hash Map","String","Sliding Window"),
              c("Google","Amazon","Meta","Microsoft","Apple","Adobe"),
              92, "Asked in last 6 months", "34.0%"),
            p("Minimum Window Substring", "76", HARD, t("Hash Map","String","Sliding Window"),
              c("Google","Amazon","Meta","Microsoft","Uber"),
              75, "Asked in last 6 months", "41.0%"),
            p("Longest Repeating Character Replacement", "424", MEDIUM, t("Hash Map","String","Sliding Window"),
              c("Google","Amazon","Meta","Microsoft"),
              72, "Asked in last year", "53.0%"),
            p("Permutation in String", "567", MEDIUM, t("Hash Map","String","Sliding Window"),
              c("Amazon","Microsoft","Apple","Google"),
              70, "Asked in last year", "44.0%"),

            // ── Two Pointers ──────────────────────────────────────────────────
            p("Valid Palindrome", "125", EASY, t("Two Pointers","String"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              78, "Asked in last 6 months", "45.0%"),
            p("Two Sum II - Input Array Is Sorted", "167", MEDIUM, t("Two Pointers","Array","Binary Search"),
              c("Google","Amazon","Microsoft"),
              72, "Asked in last year", "60.0%"),

            // ── Stack ─────────────────────────────────────────────────────────
            p("Valid Parentheses", "20", EASY, t("Stack","String"),
              c("Google","Amazon","Meta","Microsoft","Apple","Bloomberg","Uber"),
              90, "Asked in last 6 months", "40.0%"),
            p("Min Stack", "155", MEDIUM, t("Stack","Design"),
              c("Google","Amazon","Meta","Microsoft"),
              82, "Asked in last 6 months", "54.0%"),
            p("Daily Temperatures", "739", MEDIUM, t("Stack","Array","Monotonic Stack"),
              c("Google","Amazon","Meta","Microsoft"),
              80, "Asked in last 6 months", "66.0%"),
            p("Car Fleet", "853", MEDIUM, t("Stack","Array","Sorting","Monotonic Stack"),
              c("Google","Waymo","Uber","Lyft"),
              65, "Asked in last year", "49.0%"),
            p("Largest Rectangle in Histogram", "84", HARD, t("Stack","Array","Monotonic Stack"),
              c("Google","Amazon","Meta","Microsoft"),
              72, "Asked in last year", "44.0%"),

            // ── Binary Search ─────────────────────────────────────────────────
            p("Binary Search", "704", EASY, t("Binary Search","Array"),
              c("Google","Amazon","Microsoft","Meta"),
              80, "Asked in last 6 months", "56.0%"),
            p("Search in Rotated Sorted Array", "33", MEDIUM, t("Binary Search","Array"),
              c("Google","Amazon","Meta","Microsoft","Apple","Uber"),
              88, "Asked in last 6 months", "40.0%"),
            p("Find Minimum in Rotated Sorted Array", "153", MEDIUM, t("Binary Search","Array"),
              c("Google","Amazon","Microsoft","Meta","LinkedIn"),
              82, "Asked in last 6 months", "49.0%"),
            p("Koko Eating Bananas", "875", MEDIUM, t("Binary Search","Array"),
              c("Amazon","Google","Meta"),
              72, "Asked in last year", "46.0%"),
            p("Median of Two Sorted Arrays", "4", HARD, t("Binary Search","Array","Divide & Conquer"),
              c("Google","Amazon","Meta","Apple","Microsoft"),
              78, "Asked in last 6 months", "37.0%"),

            // ── Linked List ───────────────────────────────────────────────────
            p("Reverse Linked List", "206", EASY, t("Linked List","Recursion"),
              c("Google","Amazon","Meta","Microsoft","Apple","Adobe"),
              88, "Asked in last 6 months", "74.0%"),
            p("Merge Two Sorted Lists", "21", EASY, t("Linked List","Recursion"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              85, "Asked in last 6 months", "63.0%"),
            p("Linked List Cycle", "141", EASY, t("Linked List","Hash Table","Two Pointers"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              88, "Asked in last 6 months", "49.0%"),
            p("Remove Nth Node From End of List", "19", MEDIUM, t("Linked List","Two Pointers"),
              c("Google","Amazon","Meta","Microsoft"),
              80, "Asked in last 6 months", "41.0%"),
            p("LRU Cache", "146", MEDIUM, t("Linked List","Hash Map","Design"),
              c("Google","Amazon","Meta","Microsoft","Apple","Uber"),
              90, "Asked in last 6 months", "42.0%"),
            p("Merge K Sorted Lists", "23", HARD, t("Linked List","Heap","Merge Sort","Divide & Conquer"),
              c("Google","Amazon","Meta","Microsoft","Apple","Uber"),
              82, "Asked in last 6 months", "51.0%"),
            p("Reorder List", "143", MEDIUM, t("Linked List","Two Pointers","Stack","Recursion"),
              c("Google","Amazon","Meta","Microsoft"),
              72, "Asked in last year", "59.0%"),

            // ── Trees ─────────────────────────────────────────────────────────
            p("Invert Binary Tree", "226", EASY, t("Tree","DFS","BFS","Binary Tree"),
              c("Google","Amazon","Meta","Microsoft"),
              82, "Asked in last 6 months", "77.0%"),
            p("Maximum Depth of Binary Tree", "104", EASY, t("Tree","DFS","BFS","Binary Tree"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              85, "Asked in last 6 months", "74.0%"),
            p("Same Tree", "100", EASY, t("Tree","DFS","BFS","Binary Tree"),
              c("Google","Amazon","Meta","Microsoft"),
              80, "Asked in last 6 months", "58.0%"),
            p("Subtree of Another Tree", "572", EASY, t("Tree","DFS","String Matching","Binary Tree","Hash Function"),
              c("Amazon","Google","Microsoft"),
              72, "Asked in last year", "46.0%"),
            p("Lowest Common Ancestor of a Binary Search Tree", "235", MEDIUM, t("Tree","DFS","BST","Binary Search Tree"),
              c("Google","Amazon","Meta","Microsoft"),
              82, "Asked in last 6 months", "64.0%"),
            p("Binary Tree Level Order Traversal", "102", MEDIUM, t("Tree","BFS","Binary Tree"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              85, "Asked in last 6 months", "65.0%"),
            p("Validate Binary Search Tree", "98", MEDIUM, t("Tree","DFS","BST"),
              c("Google","Amazon","Meta","Microsoft","Apple","Bloomberg"),
              85, "Asked in last 6 months", "33.0%"),
            p("Kth Smallest Element in a BST", "230", MEDIUM, t("Tree","DFS","BST","Binary Search"),
              c("Google","Amazon","Meta","Microsoft"),
              78, "Asked in last year", "72.0%"),
            p("Construct Binary Tree from Preorder and Inorder", "105", MEDIUM, t("Tree","DFS","Hash Map","Divide & Conquer"),
              c("Google","Amazon","Meta","Microsoft"),
              78, "Asked in last year", "62.0%"),
            p("Binary Tree Maximum Path Sum", "124", HARD, t("Tree","DFS","Dynamic Programming","Binary Tree"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              78, "Asked in last 6 months", "39.0%"),
            p("Serialize and Deserialize Binary Tree", "297", HARD, t("Tree","DFS","BFS","Design","String"),
              c("Google","Amazon","Meta","Microsoft"),
              78, "Asked in last 6 months", "57.0%"),

            // ── Trie ──────────────────────────────────────────────────────────
            p("Implement Trie (Prefix Tree)", "208", MEDIUM, t("Trie","Hash Table","Design","String"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              82, "Asked in last 6 months", "63.0%"),
            p("Design Add and Search Words Data Structure", "211", MEDIUM, t("Trie","DFS","Design","String"),
              c("Google","Amazon","Meta"),
              72, "Asked in last year", "44.0%"),
            p("Word Search II", "212", HARD, t("Trie","Array","DFS","Backtracking","Matrix"),
              c("Google","Amazon","Meta","Microsoft"),
              70, "Asked in last year", "37.0%"),

            // ── Heap / Priority Queue ─────────────────────────────────────────
            p("Kth Largest Element in a Stream", "703", EASY, t("Heap","Tree","Design","Binary Search Tree","Data Stream"),
              c("Amazon","Google","Meta","Microsoft"),
              78, "Asked in last 6 months", "56.0%"),
            p("Last Stone Weight", "1046", EASY, t("Heap","Array"),
              c("Amazon","Google"),
              70, "Asked in last year", "64.0%"),
            p("K Closest Points to Origin", "973", MEDIUM, t("Heap","Array","Math","Quickselect","Sorting"),
              c("Google","Amazon","Meta","Microsoft","Uber"),
              82, "Asked in last 6 months", "66.0%"),
            p("Find Median from Data Stream", "295", HARD, t("Heap","Two Pointers","Sorting","Design","Data Stream"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              78, "Asked in last 6 months", "51.0%"),
            p("Task Scheduler", "621", MEDIUM, t("Heap","Array","Hash Table","Greedy","Counting","Sorting"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              78, "Asked in last 6 months", "57.0%"),

            // ── Graphs ────────────────────────────────────────────────────────
            p("Number of Islands", "200", MEDIUM, t("Array","DFS","BFS","Matrix","Union Find"),
              c("Google","Amazon","Meta","Microsoft","Apple","Uber"),
              92, "Asked in last 6 months", "58.0%"),
            p("Clone Graph", "133", MEDIUM, t("Graph","DFS","BFS","Hash Table"),
              c("Google","Amazon","Meta","Microsoft"),
              80, "Asked in last 6 months", "57.0%"),
            p("Pacific Atlantic Water Flow", "417", MEDIUM, t("Graph","DFS","BFS","Array","Matrix"),
              c("Google","Amazon","Meta"),
              72, "Asked in last year", "52.0%"),
            p("Course Schedule", "207", MEDIUM, t("Graph","DFS","BFS","Topological Sort"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              85, "Asked in last 6 months", "47.0%"),
            p("Course Schedule II", "210", MEDIUM, t("Graph","DFS","BFS","Topological Sort"),
              c("Google","Amazon","Meta","Microsoft"),
              82, "Asked in last 6 months", "49.0%"),
            p("Word Ladder", "127", HARD, t("Graph","BFS","Hash Table","String"),
              c("Google","Amazon","Meta","Microsoft"),
              72, "Asked in last year", "36.0%"),
            p("Walls and Gates", "286", MEDIUM, t("Graph","BFS","Array","Matrix"),
              c("Meta","Google","Amazon","Microsoft"),
              78, "Asked in last year", "60.0%"),
            p("Rotting Oranges", "994", MEDIUM, t("Graph","BFS","Array","Matrix"),
              c("Amazon","Google","Meta","Microsoft"),
              78, "Asked in last year", "53.0%"),
            p("Graph Valid Tree", "261", MEDIUM, t("Graph","DFS","BFS","Union Find"),
              c("Google","Meta","Amazon","Microsoft"),
              72, "Asked in last year", "46.0%"),
            p("Number of Connected Components in Undirected Graph", "323", MEDIUM, t("Graph","DFS","BFS","Union Find"),
              c("Google","Meta","Amazon","LinkedIn"),
              72, "Asked in last year", "61.0%"),

            // ── Advanced Graphs ───────────────────────────────────────────────
            p("Network Delay Time", "743", MEDIUM, t("Graph","Dijkstra","Heap","Shortest Path"),
              c("Google","Amazon","Meta","Microsoft"),
              72, "Asked in last year", "53.0%"),
            p("Cheapest Flights Within K Stops", "787", MEDIUM, t("Graph","Bellman-Ford","DFS","BFS","Heap"),
              c("Google","Amazon","Meta","Airbnb"),
              72, "Asked in last year", "38.0%"),
            p("Reconstruct Itinerary", "332", HARD, t("Graph","DFS","Eulerian Circuit"),
              c("Google","Amazon","Meta","Airbnb"),
              65, "Asked in last year", "42.0%"),

            // ── Dynamic Programming 1D ────────────────────────────────────────
            p("Climbing Stairs", "70", EASY, t("Dynamic Programming","Math","Memoization"),
              c("Google","Amazon","Meta","Microsoft","Apple","Adobe"),
              88, "Asked in last 6 months", "52.0%"),
            p("House Robber", "198", MEDIUM, t("Array","Dynamic Programming"),
              c("Google","Amazon","Meta","Microsoft"),
              85, "Asked in last 6 months", "50.0%"),
            p("House Robber II", "213", MEDIUM, t("Array","Dynamic Programming"),
              c("Google","Amazon","Meta","Microsoft"),
              78, "Asked in last year", "42.0%"),
            p("Longest Palindromic Substring", "5", MEDIUM, t("String","Dynamic Programming"),
              c("Google","Amazon","Meta","Microsoft","Apple","Bloomberg"),
              85, "Asked in last 6 months", "32.0%"),
            p("Palindromic Substrings", "647", MEDIUM, t("String","Dynamic Programming"),
              c("Google","Amazon","Meta"),
              78, "Asked in last year", "67.0%"),
            p("Coin Change", "322", MEDIUM, t("Dynamic Programming","Array","BFS"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              85, "Asked in last 6 months", "43.0%"),
            p("Longest Increasing Subsequence", "300", MEDIUM, t("Array","Dynamic Programming","Binary Search"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              82, "Asked in last 6 months", "54.0%"),
            p("Word Break", "139", MEDIUM, t("Array","Hash Table","String","Dynamic Programming","Trie","Memoization"),
              c("Google","Amazon","Meta","Microsoft","Apple","Bloomberg"),
              85, "Asked in last 6 months", "46.0%"),
            p("Decode Ways", "91", MEDIUM, t("String","Dynamic Programming"),
              c("Google","Amazon","Meta","Microsoft","Facebook"),
              78, "Asked in last year", "32.0%"),
            p("Maximum Product Subarray", "152", MEDIUM, t("Array","Dynamic Programming"),
              c("Google","Amazon","Meta","Microsoft","LinkedIn"),
              82, "Asked in last 6 months", "35.0%"),

            // ── DP 2D ─────────────────────────────────────────────────────────
            p("Unique Paths", "62", MEDIUM, t("Math","Dynamic Programming","Combinatorics"),
              c("Google","Amazon","Meta","Microsoft"),
              82, "Asked in last 6 months", "64.0%"),
            p("Longest Common Subsequence", "1143", MEDIUM, t("String","Dynamic Programming"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              80, "Asked in last 6 months", "57.0%"),
            p("Edit Distance", "72", MEDIUM, t("String","Dynamic Programming"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              80, "Asked in last 6 months", "54.0%"),
            p("Interleaving String", "97", MEDIUM, t("String","Dynamic Programming","Recursion","Memoization"),
              c("Google","Amazon","Meta"),
              70, "Asked in last year", "39.0%"),
            p("Burst Balloons", "312", HARD, t("Array","Dynamic Programming","Divide & Conquer"),
              c("Google","Meta"),
              60, "Asked in last year", "58.0%"),

            // ── Greedy ────────────────────────────────────────────────────────
            p("Jump Game", "55", MEDIUM, t("Array","Dynamic Programming","Greedy"),
              c("Google","Amazon","Meta","Microsoft"),
              82, "Asked in last 6 months", "38.0%"),
            p("Jump Game II", "45", MEDIUM, t("Array","Dynamic Programming","Greedy"),
              c("Google","Amazon","Meta","Microsoft"),
              78, "Asked in last year", "40.0%"),
            p("Gas Station", "134", MEDIUM, t("Array","Greedy"),
              c("Google","Amazon","Meta","Microsoft","Uber"),
              75, "Asked in last year", "46.0%"),
            p("Hand of Straights", "846", MEDIUM, t("Array","Hash Table","Greedy","Sorting"),
              c("Google","Meta"),
              65, "Asked in last year", "55.0%"),

            // ── Intervals ─────────────────────────────────────────────────────
            p("Insert Interval", "57", MEDIUM, t("Array"),
              c("Google","Amazon","Meta","Microsoft"),
              80, "Asked in last 6 months", "38.0%"),
            p("Merge Intervals", "56", MEDIUM, t("Array","Sorting"),
              c("Google","Amazon","Meta","Microsoft","Apple","Uber","LinkedIn"),
              88, "Asked in last 6 months", "47.0%"),
            p("Non-overlapping Intervals", "435", MEDIUM, t("Array","Greedy","Sorting","Dynamic Programming"),
              c("Google","Amazon","Meta","Microsoft"),
              75, "Asked in last year", "49.0%"),
            p("Meeting Rooms", "252", EASY, t("Array","Sorting"),
              c("Meta","Google","Amazon","Microsoft","Bloomberg"),
              80, "Asked in last 6 months", "57.0%"),
            p("Meeting Rooms II", "253", MEDIUM, t("Array","Sorting","Greedy","Heap"),
              c("Meta","Google","Amazon","Microsoft","Bloomberg"),
              82, "Asked in last 6 months", "50.0%"),

            // ── Backtracking ──────────────────────────────────────────────────
            p("Subsets", "78", MEDIUM, t("Array","Backtracking","Bit Manipulation"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              82, "Asked in last 6 months", "76.0%"),
            p("Combination Sum", "39", MEDIUM, t("Array","Backtracking"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              82, "Asked in last 6 months", "70.0%"),
            p("Permutations", "46", MEDIUM, t("Array","Backtracking"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              85, "Asked in last 6 months", "77.0%"),
            p("Word Search", "79", MEDIUM, t("Array","Backtracking","DFS","Matrix"),
              c("Google","Amazon","Meta","Microsoft","Apple","Bloomberg"),
              82, "Asked in last 6 months", "40.0%"),
            p("N-Queens", "51", HARD, t("Array","Backtracking"),
              c("Google","Amazon","Meta","Microsoft"),
              72, "Asked in last year", "66.0%"),
            p("Palindrome Partitioning", "131", MEDIUM, t("String","Dynamic Programming","Backtracking"),
              c("Google","Amazon","Meta"),
              75, "Asked in last year", "68.0%"),

            // ── Bit Manipulation ──────────────────────────────────────────────
            p("Number of 1 Bits", "191", EASY, t("Divide & Conquer","Bit Manipulation"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              78, "Asked in last 6 months", "73.0%"),
            p("Counting Bits", "338", EASY, t("Dynamic Programming","Bit Manipulation"),
              c("Google","Amazon","Meta","Microsoft"),
              75, "Asked in last year", "77.0%"),
            p("Reverse Bits", "190", EASY, t("Divide & Conquer","Bit Manipulation"),
              c("Apple","Google","Amazon","Microsoft"),
              72, "Asked in last year", "57.0%"),
            p("Single Number", "136", EASY, t("Array","Bit Manipulation"),
              c("Google","Amazon","Meta","Microsoft","Apple","Bloomberg"),
              85, "Asked in last 6 months", "72.0%"),
            p("Missing Number", "268", EASY, t("Array","Bit Manipulation","Math","Sorting","Hash Table"),
              c("Google","Amazon","Meta","Microsoft"),
              82, "Asked in last 6 months", "64.0%"),
            p("Sum of Two Integers", "371", MEDIUM, t("Math","Bit Manipulation"),
              c("Google","Amazon","Meta","Microsoft"),
              70, "Asked in last year", "51.0%"),

            // ── Math ──────────────────────────────────────────────────────────
            p("Spiral Matrix", "54", MEDIUM, t("Array","Matrix","Simulation"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              80, "Asked in last 6 months", "48.0%"),
            p("Rotate Image", "48", MEDIUM, t("Array","Math","Matrix"),
              c("Google","Amazon","Meta","Microsoft"),
              78, "Asked in last year", "73.0%"),
            p("Set Matrix Zeroes", "73", MEDIUM, t("Array","Hash Table","Matrix"),
              c("Google","Amazon","Meta","Microsoft"),
              75, "Asked in last year", "55.0%"),
            p("Happy Number", "202", EASY, t("Hash Table","Math","Two Pointers"),
              c("Google","Amazon","Microsoft"),
              72, "Asked in last year", "55.0%"),
            p("Plus One", "66", EASY, t("Array","Math"),
              c("Google","Amazon","Meta","Microsoft","Apple"),
              78, "Asked in last 6 months", "44.0%")
        );

        problemRepository.saveAll(problems);
    }

    private static final Problem.Difficulty EASY   = Problem.Difficulty.EASY;
    private static final Problem.Difficulty MEDIUM = Problem.Difficulty.MEDIUM;
    private static final Problem.Difficulty HARD   = Problem.Difficulty.HARD;

    private List<String> t(String... topics) { return Arrays.asList(topics); }
    private List<String> c(String... companies) { return Arrays.asList(companies); }

    private Problem p(String title, String lcId, Problem.Difficulty diff,
                      List<String> topics, List<String> companies,
                      int frequency, String freqTag, String acceptanceRate) {
        return Problem.builder()
                .title(title)
                .leetcodeId(lcId)
                .leetcodeSlug(title.toLowerCase().replaceAll("[^a-z0-9]+", "-"))
                .leetcodeUrl("https://leetcode.com/problems/" +
                             title.toLowerCase().replaceAll("[^a-z0-9]+", "-"))
                .difficulty(diff)
                .topics(topics)
                .companies(companies)
                .frequency(frequency)
                .frequencyTag(freqTag)
                .acceptanceRate(acceptanceRate)
                .isPremium(false)
                .build();
    }
}
