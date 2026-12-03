package com.tamagotchi.pet;

/**
 * Forest balance: how many finds come up a day and how rare they are. Prices are listed in {@link Mushroom} and
 * {@link Berry}.
 */
final class ForestRules {

    /** Places on the ground of the clearing; they are the first spots. */
    static final int GROUND_SPOTS = 4;
    /** Places on tree trunks and the fallen log; they follow the ground spots. */
    static final int WOOD_SPOTS = 3;
    /** Places in the undergrowth, for berries and plants; they come last. */
    static final int UNDERGROWTH_SPOTS = 3;
    static final int SPOTS = GROUND_SPOTS + WOOD_SPOTS + UNDERGROWTH_SPOTS;

    /** Each game day brings between this many finds... */
    static final int FEWEST_FINDS = 2;
    /** ...and this many, so finding one is a small event and the forest pays less than the garden. */
    static final int MOST_FINDS = 4;

    /** A rainy day brings this many more finds. */
    static final int RAIN_EXTRA_FINDS = 1;

    /** Chances (out of 100) of a common, uncommon and rare find. */
    static final int[] ODDS = {70, 25, 5};

    private ForestRules() {
    }

    /** What the spot is: the ground spots come first, then the spots on wood, then the undergrowth. */
    static Habitat habitatOf(int spot) {
        if (spot < GROUND_SPOTS) {
            return Habitat.GROUND;
        }
        return spot < GROUND_SPOTS + WOOD_SPOTS ? Habitat.WOOD : Habitat.UNDERGROWTH;
    }
}
