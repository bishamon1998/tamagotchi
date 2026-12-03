package com.tamagotchi.pet;

import java.util.List;
import java.util.Locale;

/**
 * One find in the forest's catalogue the API sends: {@code kind} is mushroom, berry or plant; {@code rarity} is common,
 * uncommon or rare; {@code price} is what the market pays, 0 when it does not buy it; a {@code poisonous} one never
 * goes in the basket.
 */
record FindInfo(String id, String kind, String rarity, int price, boolean poisonous) {

    static FindInfo of(ForestFind find) {
        return new FindInfo(find.id(), find.kind().name().toLowerCase(Locale.ROOT),
                find.rarity().name().toLowerCase(Locale.ROOT), find.price(), find.poisonous());
    }

    /** Every find, in the order of the book. */
    static List<FindInfo> all() {
        return ForestFind.all().map(FindInfo::of).toList();
    }
}
