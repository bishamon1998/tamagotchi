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
    SNOWDROP(Rarity.COMMON, 2, 6),
    CROCUS(Rarity.COMMON, 2, 7),
    PANSY(Rarity.COMMON, 2, 6),
    FORGET_ME_NOT(Rarity.COMMON, 2, 7),
    TULIP(Rarity.COMMON, 3, 9),
    CORNFLOWER(Rarity.COMMON, 3, 8),
    BLUEBELL(Rarity.COMMON, 3, 10),
    DAFFODIL(Rarity.COMMON, 3, 9),
    MARIGOLD(Rarity.COMMON, 3, 8),
    ZINNIA(Rarity.COMMON, 3, 9),
    CARNATION(Rarity.COMMON, 3, 10),
    COSMOS(Rarity.COMMON, 3, 8),
    SNAPDRAGON(Rarity.COMMON, 3, 9),
    SUNFLOWER(Rarity.COMMON, 4, 12),
    ROSE(Rarity.UNCOMMON, 4, 22),
    IRIS(Rarity.UNCOMMON, 4, 20),
    LAVENDER(Rarity.UNCOMMON, 4, 21),
    ANEMONE(Rarity.UNCOMMON, 4, 20),
    FOXGLOVE(Rarity.UNCOMMON, 4, 22),
    LILY_OF_THE_VALLEY(Rarity.UNCOMMON, 4, 23),
    HOLLYHOCK(Rarity.UNCOMMON, 4, 21),
    LILY(Rarity.UNCOMMON, 5, 26),
    PEONY(Rarity.UNCOMMON, 5, 28),
    BLEEDING_HEART(Rarity.UNCOMMON, 5, 25),
    CHRYSANTHEMUM(Rarity.UNCOMMON, 5, 25),
    DAHLIA(Rarity.UNCOMMON, 5, 27),
    FUCHSIA(Rarity.UNCOMMON, 5, 27),
    HYDRANGEA(Rarity.UNCOMMON, 5, 28),
    LOTUS(Rarity.RARE, 6, 70),
    EDELWEISS(Rarity.RARE, 7, 80),
    ORCHID(Rarity.RARE, 7, 75);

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
