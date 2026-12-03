package com.tamagotchi.pet;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Optional;

/**
 * Vegetables: their seeds are bought by name at the market and planted later, so the user knows what grows. Slower vegetables
 * cost more and earn more per day, but miss a watering and the investment is lost. Some grow only in the greenhouse,
 * and climbing ones need a trellis on their bed.
 */
enum Vegetable implements Crop {
    RADISH(3, 2, 8),
    PEAS(4, 2, 9, GrowingNeed.TRELLIS),
    CHARD(4, 2, 10),
    BOK_CHOY(4, 2, 10),
    POTATO(5, 3, 12),
    ONION(5, 3, 12),
    TURNIP(6, 3, 13),
    CARROT(6, 3, 14),
    BEET(6, 3, 14),
    KOHLRABI(7, 3, 15),
    GARLIC(7, 3, 15),
    PARSNIP(7, 3, 15),
    RUTABAGA(7, 3, 15),
    CABBAGE(8, 3, 16),
    LEEK(8, 4, 19),
    CELERY(8, 4, 20),
    ZUCCHINI(9, 4, 22),
    ACORN_SQUASH(10, 4, 24),
    BROCCOLI(10, 4, 23),
    TOMATO(10, 4, 24, GrowingNeed.GREENHOUSE, GrowingNeed.TRELLIS),
    FENNEL(11, 4, 25),
    EGGPLANT(12, 4, 28, GrowingNeed.GREENHOUSE),
    BELL_PEPPER(12, 5, 30, GrowingNeed.GREENHOUSE),
    CHILI(12, 5, 30, GrowingNeed.GREENHOUSE),
    OKRA(12, 5, 31, GrowingNeed.GREENHOUSE),
    SWEET_POTATO(12, 5, 30, GrowingNeed.GREENHOUSE),
    CAULIFLOWER(14, 5, 33),
    CORN(14, 5, 34),
    ROMANESCO(14, 5, 33),
    ASPARAGUS(16, 5, 38),
    ARTICHOKE(18, 6, 45),
    PUMPKIN(20, 6, 50);

    private final int seedPrice;
    private final int growDays;
    private final int price;
    private final EnumSet<GrowingNeed> needs = EnumSet.noneOf(GrowingNeed.class);

    Vegetable(int seedPrice, int growDays, int price, GrowingNeed... needs) {
        this.seedPrice = seedPrice;
        this.growDays = growDays;
        this.price = price;
        this.needs.addAll(Arrays.asList(needs));
    }

    /** What it needs besides a seed: the greenhouse, a trellis on its bed, or both. */
    boolean needs(GrowingNeed need) {
        return needs.contains(need);
    }

    /** What planting one costs. */
    int seedPrice() {
        return seedPrice;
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

    static Optional<Vegetable> byId(String id) {
        return Arrays.stream(values()).filter(vegetable -> vegetable.id().equals(id)).findFirst();
    }
}
