package com.tamagotchi.pet;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Mushrooms that come up in the forest, with their rarity (how often they appear), where they grow as they do in a
 * real forest (on the ground, or on trunks and the fallen log) and what the market pays for one. A poisonous one is
 * never bought: picking it only adds it to the book. A new mushroom needs only a line here, its art and its name in
 * the Mini App.
 */
enum Mushroom implements Produce {
    SHAGGY_INKCAP(Rarity.COMMON, Habitat.GROUND, 4),
    TURKEY_TAIL(Rarity.COMMON, Habitat.WOOD, 4),
    OYSTER(Rarity.COMMON, Habitat.WOOD, 5),
    ENOKI(Rarity.COMMON, Habitat.WOOD, 6),
    CHANTERELLE(Rarity.COMMON, Habitat.GROUND, 8),
    FLY_AGARIC(Rarity.UNCOMMON, Habitat.GROUND, 0, true),
    CORAL_FUNGUS(Rarity.UNCOMMON, Habitat.GROUND, 14),
    LIONS_MANE(Rarity.UNCOMMON, Habitat.WOOD, 18),
    MOREL(Rarity.UNCOMMON, Habitat.GROUND, 22),
    PORCINI(Rarity.RARE, Habitat.GROUND, 40);

    private final Rarity rarity;
    private final Habitat habitat;
    private final int price;
    private final boolean poisonous;

    Mushroom(Rarity rarity, Habitat habitat, int price) {
        this(rarity, habitat, price, false);
    }

    Mushroom(Rarity rarity, Habitat habitat, int price, boolean poisonous) {
        this.rarity = rarity;
        this.habitat = habitat;
        this.price = price;
        this.poisonous = poisonous;
    }

    Rarity rarity() {
        return rarity;
    }

    /** Where it grows: it comes up only on spots of this kind. */
    Habitat habitat() {
        return habitat;
    }

    /** Poisonous: it goes in the book but not in the basket, and the market does not buy it. */
    boolean poisonous() {
        return poisonous;
    }

    @Override
    public int price() {
        return price;
    }

    @Override
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    static List<Mushroom> of(Rarity rarity) {
        return Arrays.stream(values()).filter(mushroom -> mushroom.rarity == rarity).toList();
    }

    /** The mushrooms the market buys. */
    static Stream<Mushroom> edible() {
        return Arrays.stream(values()).filter(mushroom -> !mushroom.poisonous);
    }

    static Optional<Mushroom> byId(String id) {
        return Arrays.stream(values()).filter(mushroom -> mushroom.id().equals(id)).findFirst();
    }
}
