package com.tamagotchi.pet;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Anything that grows in a bed: a flower (a surprise from a seed packet) or a vegetable (planted knowingly). Each has
 * its own growth time and the price the market pays for it.
 */
sealed interface Crop extends Produce permits Flower, Vegetable {

    /** Days of watering until it blooms or is ripe. */
    int growDays();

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
