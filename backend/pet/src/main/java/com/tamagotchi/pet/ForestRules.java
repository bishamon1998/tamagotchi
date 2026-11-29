package com.tamagotchi.pet;

/** Forest balance: how many mushrooms come up a day and how rare they are. Prices are listed in {@link Mushroom}. */
final class ForestRules {

    /** Places on the ground of the clearing; they are the first spots. */
    static final int GROUND_SPOTS = 4;
    /** Places on tree trunks and the fallen log; they follow the ground spots. */
    static final int WOOD_SPOTS = 3;
    static final int SPOTS = GROUND_SPOTS + WOOD_SPOTS;

    /** Each game day brings between this many mushrooms... */
    static final int FEWEST_MUSHROOMS = 1;
    /** ...and this many, so finding one is a small event and the forest pays less than the garden. */
    static final int MOST_MUSHROOMS = 3;

    /** A rainy day brings this many more mushrooms. */
    static final int RAIN_EXTRA_MUSHROOMS = 1;

    /** Chances (out of 100) of a common, uncommon and rare mushroom. */
    static final int[] ODDS = {70, 25, 5};

    private ForestRules() {
    }

    /** What the spot is: the ground spots come first, then the spots on wood. */
    static Habitat habitatOf(int spot) {
        return spot < GROUND_SPOTS ? Habitat.GROUND : Habitat.WOOD;
    }
}
