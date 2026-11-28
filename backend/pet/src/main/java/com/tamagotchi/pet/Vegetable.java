package com.tamagotchi.pet;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Vegetables: their seeds are bought for one bed at planting time, so the user knows what grows. Slower vegetables
 * cost more and earn more per day, but miss a watering and the investment is lost.
 */
enum Vegetable implements Crop {
    PEAS(4, 2, 9),
    CARROT(6, 3, 14),
    CABBAGE(8, 3, 16),
    TOMATO(10, 4, 24),
    EGGPLANT(12, 4, 28),
    CORN(14, 5, 34),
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
