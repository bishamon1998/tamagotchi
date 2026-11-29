package com.tamagotchi.pet;

/** SQL for the forest: the day its mushrooms came up, the mushrooms standing now and the ones found so far. */
final class ForestSql {

    static final String CREATE_IF_MISSING = """
            INSERT INTO forests (user_id, grown_day)
            VALUES (:userId, NULL)
            ON CONFLICT (user_id) DO NOTHING
            """;

    /** Locks the forest so two quick taps cannot pick the same mushroom or grow the day's mushrooms twice. */
    static final String FIND_GROWN_DAY_FOR_UPDATE = """
            SELECT grown_day
            FROM forests
            WHERE user_id = :userId
            FOR UPDATE
            """;

    static final String SET_GROWN_DAY = "UPDATE forests SET grown_day = :day WHERE user_id = :userId";

    static final String CLEAR = "DELETE FROM forest_mushrooms WHERE user_id = :userId";

    static final String GROW = """
            INSERT INTO forest_mushrooms (user_id, spot, mushroom)
            VALUES (:userId, :spot, :mushroom)
            """;

    static final String FIND_STANDING = """
            SELECT spot, mushroom
            FROM forest_mushrooms
            WHERE user_id = :userId
            ORDER BY spot
            """;

    static final String PICK = "DELETE FROM forest_mushrooms WHERE user_id = :userId AND spot = :spot";

    static final String FIND_DISCOVERED = "SELECT mushroom FROM discovered_mushrooms WHERE user_id = :userId";

    static final String DISCOVER = """
            INSERT INTO discovered_mushrooms (user_id, mushroom, discovered_at)
            VALUES (:userId, :mushroom, :discoveredAt)
            ON CONFLICT (user_id, mushroom) DO NOTHING
            """;

    private ForestSql() {
    }
}
