package com.tamagotchi.pet;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * One mushroom in the catalogue the API sends: {@code rarity} is common, uncommon or rare; {@code price} is what the
 * market pays; a {@code poisonous} one is not bought and never goes in the basket.
 */
record MushroomInfo(String id, String rarity, int price, boolean poisonous) {

    static MushroomInfo of(Mushroom mushroom) {
        return new MushroomInfo(mushroom.id(), mushroom.rarity().name().toLowerCase(Locale.ROOT), mushroom.price(),
                mushroom.poisonous());
    }

    /** Every mushroom, in the order of the book. */
    static List<MushroomInfo> all() {
        return Arrays.stream(Mushroom.values()).map(MushroomInfo::of).toList();
    }
}
