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
    DAISY(FlowerRarity.COMMON, 2, 6),
    POPPY(FlowerRarity.COMMON, 2, 7),
    TULIP(FlowerRarity.COMMON, 3, 9),
    CORNFLOWER(FlowerRarity.COMMON, 3, 8),
    BLUEBELL(FlowerRarity.COMMON, 3, 10),
    SUNFLOWER(FlowerRarity.COMMON, 4, 12),
    ROSE(FlowerRarity.UNCOMMON, 4, 22),
    IRIS(FlowerRarity.UNCOMMON, 4, 20),
    LAVENDER(FlowerRarity.UNCOMMON, 4, 21),
    LILY(FlowerRarity.UNCOMMON, 5, 26),
    PEONY(FlowerRarity.UNCOMMON, 5, 28),
    LOTUS(FlowerRarity.RARE, 6, 70),
    EDELWEISS(FlowerRarity.RARE, 7, 80);

    private final FlowerRarity rarity;
    private final int growDays;
    private final int price;

    Flower(FlowerRarity rarity, int growDays, int price) {
        this.rarity = rarity;
        this.growDays = growDays;
        this.price = price;
    }

    FlowerRarity rarity() {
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

    static List<Flower> of(FlowerRarity rarity) {
        return Arrays.stream(values()).filter(flower -> flower.rarity == rarity).toList();
    }

    static Optional<Flower> byId(String id) {
        return Arrays.stream(values()).filter(flower -> flower.id().equals(id)).findFirst();
    }
}
