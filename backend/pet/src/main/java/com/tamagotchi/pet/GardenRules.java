package com.tamagotchi.pet;

/**
 * Garden balance: beds, how forgetting to water hurts and seed packet prices. Each crop's growth time and market price
 * are listed with it, in {@link Flower} and {@link Vegetable}.
 */
final class GardenRules {

    /** Every garden starts with this many beds. */
    static final int FREE_BEDS = 3;
    /** The garden picture has room for this many. */
    static final int MAX_BEDS = 6;
    /** What the fourth, fifth and sixth bed cost: each more than the last, a goal to save up for. */
    static final int[] BED_PRICES = {100, 200, 350};

    /** The greenhouse has beds of its own, numbered after the garden's; heat-loving vegetables grow only there. */
    static final int GREENHOUSE_BEDS = 3;
    static final int GREENHOUSE_PRICE = 300;
    /** Every bed number there is: the garden's, then the greenhouse's. */
    static final int ALL_BEDS = MAX_BEDS + GREENHOUSE_BEDS;

    /** A trellis stays on its bed for good; climbing vegetables cannot be planted without one. */
    static final int TRELLIS_PRICE = 30;
    /** A bag of compost speeds one plant up by this many days of growth, once. */
    static final int COMPOST_PRICE = 15;
    static final int COMPOST_DAYS = 1;

    /** A plant that missed this many whole days of water wilts; watering it saves it. */
    static final int DRY_DAYS_TO_WILT = 1;
    /** A plant that missed this many whole days in a row dies, and its bed is free again. */
    static final int DRY_DAYS_TO_DIE = 2;

    /** Common seeds are cheap and mostly grow common flowers; rare ones cost more and bloom rarer. */
    static final int COMMON_SEED_PRICE = 10;
    static final int RARE_SEED_PRICE = 40;

    // Chances (out of 100) of each rarity per seed kind.
    static final int[] COMMON_SEED_ODDS = {80, 18, 2};
    static final int[] RARE_SEED_ODDS = {30, 50, 20};


    /** Tester tools: seeds to plant at once. */
    static final int TESTER_COMMON_SEEDS = 5;
    static final int TESTER_RARE_SEEDS = 2;
    /** Tester tools: seeds of every vegetable to plant at once. */
    static final int TESTER_VEGETABLE_SEEDS = 1;

    private GardenRules() {
    }

    static boolean inGreenhouse(int bed) {
        return bed >= MAX_BEDS;
    }
}
