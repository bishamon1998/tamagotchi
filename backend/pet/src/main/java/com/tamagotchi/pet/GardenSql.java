package com.tamagotchi.pet;

/** SQL for the garden: seeds (flower packets and vegetables) and the vase per user, the plants in the beds, the basket and the flowers discovered. */
final class GardenSql {

    static final String CREATE_IF_MISSING = """
            INSERT INTO gardens (user_id, common_seeds, rare_seeds, free_seed_day)
            VALUES (:userId, 0, 0, NULL)
            ON CONFLICT (user_id) DO NOTHING
            """;

    /** Locks the garden so two quick taps cannot plant the same seed or water the same bed twice. */
    static final String FIND_FOR_UPDATE = """
            SELECT common_seeds, rare_seeds, free_seed_day
            FROM gardens
            WHERE user_id = :userId
            FOR UPDATE
            """;

    static final String SAVE = """
            UPDATE gardens
            SET common_seeds = :commonSeeds, rare_seeds = :rareSeeds, free_seed_day = :freeSeedDay
            WHERE user_id = :userId
            """;

    static final String FIND_BEDS = "SELECT beds FROM gardens WHERE user_id = :userId";

    static final String ADD_BED = "UPDATE gardens SET beds = beds + 1 WHERE user_id = :userId";

    static final String FIND_PLANTS = """
            SELECT bed, crop, seed, planted_day, waterings, last_watered_day, composted
            FROM garden_plants
            WHERE user_id = :userId
            ORDER BY bed
            """;

    static final String PLANT = """
            INSERT INTO garden_plants (user_id, bed, crop, seed, planted_day, waterings, last_watered_day)
            VALUES (:userId, :bed, :crop, :seed, :plantedDay, 0, NULL)
            """;

    static final String WATER = """
            UPDATE garden_plants
            SET waterings = :waterings, last_watered_day = :lastWateredDay
            WHERE user_id = :userId AND bed = :bed
            """;

    static final String COMPOST = """
            UPDATE garden_plants
            SET waterings = :waterings, composted = TRUE
            WHERE user_id = :userId AND bed = :bed
            """;

    static final String FIND_SUPPLIES = "SELECT greenhouse, trellises, compost FROM gardens WHERE user_id = :userId";

    static final String BUY_GREENHOUSE = "UPDATE gardens SET greenhouse = TRUE WHERE user_id = :userId";

    static final String ADD_TRELLISES = "UPDATE gardens SET trellises = trellises + :change WHERE user_id = :userId";

    static final String ADD_COMPOST = "UPDATE gardens SET compost = compost + :change WHERE user_id = :userId";

    static final String FIND_TRELLIS_BEDS = "SELECT bed FROM garden_trellises WHERE user_id = :userId";

    static final String PUT_TRELLIS = "INSERT INTO garden_trellises (user_id, bed) VALUES (:userId, :bed)";

    static final String CLEAR_BED = "DELETE FROM garden_plants WHERE user_id = :userId AND bed = :bed";

    static final String FIND_DISCOVERED = "SELECT flower FROM discovered_flowers WHERE user_id = :userId";

    static final String DISCOVER = """
            INSERT INTO discovered_flowers (user_id, flower, discovered_at)
            VALUES (:userId, :flower, :discoveredAt)
            ON CONFLICT (user_id, flower) DO NOTHING
            """;

    static final String FIND_VASE = "SELECT vase_flower FROM gardens WHERE user_id = :userId";

    static final String SET_VASE = "UPDATE gardens SET vase_flower = :flower WHERE user_id = :userId";

    static final String FIND_BASKET = """
            SELECT crop, count
            FROM garden_basket
            WHERE user_id = :userId AND count > 0
            """;

    static final String ADD_TO_BASKET = """
            INSERT INTO garden_basket (user_id, crop, count)
            VALUES (:userId, :crop, 1)
            ON CONFLICT (user_id, crop) DO UPDATE SET count = garden_basket.count + 1
            """;

    /** Takes one crop out of the basket if there is one; the update count says whether it was there. */
    static final String TAKE_FROM_BASKET = """
            UPDATE garden_basket
            SET count = count - 1
            WHERE user_id = :userId AND crop = :crop AND count > 0
            """;

    static final String FIND_VEGETABLE_SEEDS = """
            SELECT vegetable, count
            FROM vegetable_seeds
            WHERE user_id = :userId AND count > 0
            """;

    static final String ADD_VEGETABLE_SEED = """
            INSERT INTO vegetable_seeds (user_id, vegetable, count)
            VALUES (:userId, :vegetable, :count)
            ON CONFLICT (user_id, vegetable) DO UPDATE SET count = vegetable_seeds.count + :count
            """;

    /** Takes one seed of the vegetable if there is one; the update count says whether it was there. */
    static final String TAKE_VEGETABLE_SEED = """
            UPDATE vegetable_seeds
            SET count = count - 1
            WHERE user_id = :userId AND vegetable = :vegetable AND count > 0
            """;

    private GardenSql() {
    }
}
