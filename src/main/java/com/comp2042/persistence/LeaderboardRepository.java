
package com.comp2042.persistence;

import com.comp2042.model.leaderboard.Leaderboard;

import java.io.IOException;

// F09 - Abstraction for leaderboard persistence.
public interface LeaderboardRepository {

    Leaderboard load() throws IOException;

    void save(Leaderboard leaderboard) throws IOException;
}
