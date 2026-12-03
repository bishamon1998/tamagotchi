package com.tamagotchi.pet;

/** SQL for the forest: the day its finds came up, the finds standing now and the ones found so far. */
final class ForestSql {

    static final String CREATE_IF_MISSING = """
            INSERT INTO forests (user_id, grown_day)
            VALUES (:userId, NULL)
            ON CONFLICT (user_id) DO NOTHING
            """;

    /** Locks the forest so two quick taps cannot pick the same find or grow the day's finds twice. */
    static final String FIND_GROWN_DAY_FOR_UPDATE = """
            SELECT grown_day
            FROM forests
            WHERE user_id = :userId
            FOR UPDATE
            """;

    static final String SET_GROWN_DAY = "UPDATE forests SET grown_day = :day WHERE user_id = :userId";

    static final String CLEAR = "DELETE FROM forest_finds WHERE user_id = :userId";

    static final String GROW = """
            INSERT INTO forest_finds (user_id, spot, find)
            VALUES (:userId, :spot, :find)
            """;

    static final String FIND_STANDING = """
            SELECT spot, find
            FROM forest_finds
            WHERE user_id = :userId
            ORDER BY spot
            """;

    static final String PICK = "DELETE FROM forest_finds WHERE user_id = :userId AND spot = :spot";

    static final String FIND_DISCOVERED = "SELECT find FROM discovered_finds WHERE user_id = :userId";

    static final String DISCOVER = """
            INSERT INTO discovered_finds (user_id, find, discovered_at)
            VALUES (:userId, :find, :discoveredAt)
            ON CONFLICT (user_id, find) DO NOTHING
            """;

    private ForestSql() {
    }
}
