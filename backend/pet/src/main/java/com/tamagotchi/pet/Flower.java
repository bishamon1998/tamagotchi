package com.tamagotchi.pet;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Every flower that can grow in the garden, with its rarity (how likely a seed packet grows it), the days of watering
 * it needs to bloom and what the market pays for it. Rarer flowers take longer and pay more. A new flower needs only a
 * line here, its art and its name in the Mini App.
 */
enum Flower implements Crop {
    DAISY(Rarity.COMMON, 2, 6),
    POPPY(Rarity.COMMON, 2, 7),
    TULIP(Rarity.COMMON, 3, 9),
    CORNFLOWER(Rarity.COMMON, 3, 8),
    BLUEBELL(Rarity.COMMON, 3, 10),
    SUNFLOWER(Rarity.COMMON, 4, 12),
    ROSE(Rarity.UNCOMMON, 4, 22),
    IRIS(Rarity.UNCOMMON, 4, 20),
    LAVENDER(Rarity.UNCOMMON, 4, 21),
    LILY(Rarity.UNCOMMON, 5, 26),
    PEONY(Rarity.UNCOMMON, 5, 28),
    LOTUS(Rarity.RARE, 6, 70),
    EDELWEISS(Rarity.RARE, 7, 80);

    private final Rarity rarity;
    private final int growDays;
    private final int price;

    Flower(Rarity rarity, int growDays, int price) {
        this.rarity = rarity;
        this.growDays = growDays;
        this.price = price;
    }

    Rarity rarity() {
        return rarity;
    }

    @Override
    public int growDays() {
        return growDays;
    }

    @Override
    public int price() {
        return price;
    }

    @Override
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    static List<Flower> of(Rarity rarity) {
        return Arrays.stream(values()).filter(flower -> flower.rarity == rarity).toList();
    }

    static Optional<Flower> byId(String id) {
        return Arrays.stream(values()).filter(flower -> flower.id().equals(id)).findFirst();
    }
}
