
package com.comp2042.model.leaderboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

// F09 - Manage ranked high score records.
public final class Leaderboard {

    public static final int MAX_ENTRIES = 10;

    // Highest score first.
    // More collected coins break score ties.
    // Earlier achievement time breaks remaining ties.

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

    private final Map<
            LeaderboardCategory,
            List<LeaderboardEntry>
            > rankings = new HashMap<>();

    // =====================================================
    // Qualification
    // =====================================================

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

    public int getHighScore(
            LeaderboardCategory category) {

        List<LeaderboardEntry> entries =
                getEntries(category);

        if (entries.isEmpty()) {

            return 0;
        }

        return entries.getFirst().score();
    }

    public int getEntryCount(
            LeaderboardCategory category) {

        return getEntries(category).size();
    }

    public boolean isEmpty(
            LeaderboardCategory category) {

        return getEntries(category).isEmpty();
    }

    // =====================================================
    // Persistence support
    // =====================================================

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

    public void clear(
            LeaderboardCategory category) {

        Objects.requireNonNull(category);

        rankings.remove(category);
    }

    public void clearAll() {

        rankings.clear();
    }
}
