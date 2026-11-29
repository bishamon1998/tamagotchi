package com.tamagotchi.pet;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Vegetables: their seeds are bought by name at the market and planted later, so the user knows what grows. Slower vegetables
 * cost more and earn more per day, but miss a watering and the investment is lost.
 */
enum Vegetable implements Crop {
    RADISH(3, 2, 8),
    PEAS(4, 2, 9),
    CHARD(4, 2, 10),
    ONION(5, 3, 12),
    TURNIP(6, 3, 13),
    CARROT(6, 3, 14),
    BEET(6, 3, 14),
    KOHLRABI(7, 3, 15),
    GARLIC(7, 3, 15),
    CABBAGE(8, 3, 16),
    LEEK(8, 4, 19),
    CELERY(8, 4, 20),
    ZUCCHINI(9, 4, 22),
    BROCCOLI(10, 4, 23),
    TOMATO(10, 4, 24),
    FENNEL(11, 4, 25),
    EGGPLANT(12, 4, 28),
    BELL_PEPPER(12, 5, 30),
    CHILI(12, 5, 30),
    OKRA(12, 5, 31),
    CAULIFLOWER(14, 5, 33),
    CORN(14, 5, 34),
    ARTICHOKE(18, 6, 45),
    PUMPKIN(20, 6, 50);

    private final int seedPrice;
    private final int growDays;
    private final int price;

    Vegetable(int seedPrice, int growDays, int price) {
        this.seedPrice = seedPrice;
        this.growDays = growDays;
        this.price = price;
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
