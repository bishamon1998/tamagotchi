package com.tamagotchi.pet;

import java.util.Locale;

/** What a vegetable needs to be planted besides a seed: the warmth of the greenhouse, or a trellis to climb. */
enum GrowingNeed {
    GREENHOUSE,
    TRELLIS;

    String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
