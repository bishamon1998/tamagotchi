package com.tamagotchi.pet;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Garden supplies sold at the market and kept until used: a trellis for a bed, or a bag of compost for a plant. */
enum Supply {
    TRELLIS(GardenRules.TRELLIS_PRICE),
    COMPOST(GardenRules.COMPOST_PRICE);

    private final int price;

    Supply(int price) {
        this.price = price;
    }

    int price() {
        return price;
    }

    String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    static Optional<Supply> byId(String id) {
        return Arrays.stream(values()).filter(supply -> supply.id().equals(id)).findFirst();
    }
}
