package com.comp2042.model.leaderboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

// F09 - Manage ranked high score records.

/**
 * Manages independent collections of ranked high score records.
 *
 * <p>Each {@link LeaderboardCategory} maintains its own
 * ranking containing at most {@link #MAX_ENTRIES} entries.</p>
 *
 * <p>Entries are ranked according to the following criteria:</p>
 *
 * <ol>
 *     <li>Higher score points receive higher priority.</li>
 *     <li>Higher collected coin counts break score ties.</li>
 *     <li>Earlier achievement timestamps break remaining ties.</li>
 * </ol>
 *
 * <p>Zero-score results do not qualify for inclusion.
 * When a ranking is full, a new entry must outrank
 * the lowest-ranked existing entry.</p>
 *
 * <p>Rankings are maintained in memory. Persistent storage
 * is coordinated separately through {@link LeaderboardService}.</p>
 *
 * @see LeaderboardEntry
 * @see LeaderboardCategory
 * @see LeaderboardService
 */
public final class Leaderboard {

    /** Maximum number of retained entries per category. */
    public static final int MAX_ENTRIES = 10;

    // Highest score first.
    // More collected coins break score ties.
    // Earlier achievement time breaks remaining ties.

    /**
     * Comparator defining the leaderboard ranking order.
     *
     * <p>Score and collected coin count are compared in
     * descending order, followed by achievement time
     * in ascending order.</p>
     *
     * <p>Player names do not affect ranking priority.</p>
     */
    private static final Comparator<LeaderboardEntry>
            RANKING_ORDER = Comparator

            .comparingInt(LeaderboardEntry::score)
            .reversed()

            .thenComparing(
                    Comparator.comparingInt(
                            LeaderboardEntry::coinsCollected
                    ).reversed()
            )

            .thenComparing(
                    LeaderboardEntry::achievedAt
            );

    /**
     * Mutable ranked entries organised by leaderboard category.
     *
     * <p>Each stored list is maintained in ranking order
     * and contains no more than the configured maximum
     * number of entries.</p>
     */
    private final Map<
            LeaderboardCategory,
            List<LeaderboardEntry>
            > rankings = new HashMap<>();

    // =====================================================
    // Qualification
    // =====================================================

    /**
     * Determines whether an entry qualifies for inclusion
     * in the specified leaderboard category.
     *
     * <p>Zero-score entries never qualify. Positive-score
     * entries automatically qualify when the category
     * contains fewer than {@link #MAX_ENTRIES} records.</p>
     *
     * <p>When the ranking is full, the entry must rank
     * strictly higher than the lowest-ranked existing
     * entry according to the configured comparator.</p>
     *
     * <p>This method does not modify the leaderboard.</p>
     *
     * @param category the leaderboard category to inspect
     * @param entry the proposed leaderboard entry
     * @return {@code true} if the entry qualifies for inclusion;
     *         otherwise {@code false}
     * @throws NullPointerException if either argument is null
     */
    public boolean qualifies(
            LeaderboardCategory category,
            LeaderboardEntry entry) {

        Objects.requireNonNull(category);

        Objects.requireNonNull(entry);

        // Do not record zero-score games.

        if (entry.score() == 0) {

            return false;
        }

        List<LeaderboardEntry> entries =
                rankings.getOrDefault(
                        category,
                        List.of()
                );

        if (entries.size() < MAX_ENTRIES) {

            return true;
        }

        LeaderboardEntry lowestRanked =
                entries.get(
                        entries.size() - 1
                );

        return RANKING_ORDER.compare(
                entry,
                lowestRanked
        ) < 0;
    }

    // =====================================================
    // Record a score
    // =====================================================

    /**
     * Attempts to add a qualifying score to a category.
     *
     * <p>The proposed entry is first checked using
     * {@link #qualifies(LeaderboardCategory, LeaderboardEntry)}.</p>
     *
     * <p>Accepted entries are inserted into the category's
     * ranking and sorted using the configured comparator.
     * If insertion exceeds the maximum ranking size,
     * the lowest-ranked entry is removed.</p>
     *
     * <p>Rejected entries leave the existing ranking unchanged.</p>
     *
     * @param category the category in which to record the entry
     * @param entry the proposed leaderboard entry
     * @return {@code true} if the entry is accepted;
     *         otherwise {@code false}
     * @throws NullPointerException if either argument is null
     */
    public boolean recordScore(
            LeaderboardCategory category,
            LeaderboardEntry entry) {

        if (!qualifies(category, entry)) {

            return false;
        }

        List<LeaderboardEntry> entries =
                rankings.computeIfAbsent(
                        category,
                        key -> new ArrayList<>()
                );

        entries.add(entry);

        entries.sort(RANKING_ORDER);

        if (entries.size() > MAX_ENTRIES) {

            entries.remove(
                    entries.size() - 1
            );
        }

        return true;
    }

    // =====================================================
    // Retrieve rankings
    // =====================================================

    /**
     * Returns the current ranked entries for a category.
     *
     * <p>The returned list is an unmodifiable copy,
     * preventing callers from modifying internal rankings.</p>
     *
     * @param category the requested leaderboard category
     * @return the ranked entries, or an empty list if
     *         the category contains no records
     * @throws NullPointerException if the category is null
     */
    public List<LeaderboardEntry> getEntries(
            LeaderboardCategory category) {

        Objects.requireNonNull(category);

        return List.copyOf(
                rankings.getOrDefault(
                        category,
                        List.of()
                )
        );
    }

    /**
     * Returns the highest recorded score for a category.
     *
     * <p>Because entries are maintained in descending
     * score order, the first entry contains the highest score.</p>
     *
     * @param category the requested leaderboard category
     * @return the highest recorded score, or zero if
     *         the category contains no records
     * @throws NullPointerException if the category is null
     */
    public int getHighScore(
            LeaderboardCategory category) {

        List<LeaderboardEntry> entries =
                getEntries(category);

        if (entries.isEmpty()) {

            return 0;
        }

        return entries.getFirst().score();
    }

    /**
     * Returns the number of entries recorded in a category.
     *
     * @param category the requested leaderboard category
     * @return the current number of ranked entries
     * @throws NullPointerException if the category is null
     */
    public int getEntryCount(
            LeaderboardCategory category) {

        return getEntries(category).size();
    }

    /**
     * Determines whether a category contains no ranked records.
     *
     * @param category the requested leaderboard category
     * @return {@code true} if the category is empty
     * @throws NullPointerException if the category is null
     */
    public boolean isEmpty(
            LeaderboardCategory category) {

        return getEntries(category).isEmpty();
    }

    // =====================================================
    // Persistence support
    // =====================================================

    /**
     * Creates an immutable snapshot of all stored rankings.
     *
     * <p>Both the outer map and the individual category
     * lists are copied into unmodifiable collections.
     * Their entries and category keys are immutable records.</p>
     *
     * <p>The snapshot allows persistence components to
     * inspect the complete leaderboard without exposing
     * its mutable internal collections.</p>
     *
     * @return an unmodifiable map containing the current rankings
     */
    public Map<
            LeaderboardCategory,
            List<LeaderboardEntry>
            > snapshot() {

        Map<
                LeaderboardCategory,
                List<LeaderboardEntry>
                > copy = new HashMap<>();

        rankings.forEach(
                (category, entries) ->
                        copy.put(
                                category,
                                List.copyOf(entries)
                        )
        );

        return Map.copyOf(copy);
    }

    // =====================================================
    // Reset leaderboard
    // =====================================================

    /**
     * Removes all entries belonging to the specified category.
     *
     * <p>Other leaderboard categories remain unchanged.</p>
     *
     * @param category the category to clear
     * @throws NullPointerException if the category is null
     */
    public void clear(
            LeaderboardCategory category) {

        Objects.requireNonNull(category);

        rankings.remove(category);
    }

    /**
     * Removes every category and its associated ranking.
     *
     * <p>This operation clears the in-memory leaderboard.
     * It does not directly modify persistent storage.</p>
     */
    public void clearAll() {

        rankings.clear();
    }
}