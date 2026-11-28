package com.tamagotchi.pet;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Anything that grows in a bed: a flower (a surprise from a seed packet) or a vegetable (planted knowingly). Each has
 * its own growth time and the price the market pays for it.
 */
sealed interface Crop permits Flower, Vegetable {

    /** The name in the API and the database. */
    String id();

    /** Days of watering until it blooms or is ripe. */
    int growDays();

    /** What the market pays for one. */
    int price();

    static Stream<Crop> all() {
        return Stream.concat(Stream.of(Flower.values()), Stream.of(Vegetable.values()));
    }

    static Optional<Crop> byId(String id) {
        return all().filter(crop -> crop.id().equals(id)).findFirst();
    }

    /** The longest growth of any crop, so a tester can make everything ripe at once. */
    static int longestGrowth() {
        return all().mapToInt(Crop::growDays).max().orElseThrow();
    }
}
