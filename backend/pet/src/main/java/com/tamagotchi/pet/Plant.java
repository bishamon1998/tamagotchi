package com.tamagotchi.pet;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A plant in a bed: the crop it will be (a flower stays hidden until it blooms), the seed packet it came from
 * ({@code null} for a vegetable, which is planted by name), the game day it was planted, how many days it was watered
 * and the last of them ({@code null} if never), and whether it has had its compost (which counts as days of growth).
 */
record Plant(int bed, Crop crop, SeedKind seed, LocalDate plantedDay, int waterings, LocalDate lastWateredDay,
             boolean composted) {

    /**
     * Seed until the first watering, sprout for the first half of its growth (so even a two-day crop shows one), bud for
     * the rest, then bloom.
     */
    enum Stage { SEED, SPROUT, BUD, BLOOM }

    Stage stage() {
        if (bloomed()) {
            return Stage.BLOOM;
        }
        if (waterings == 0) {
            return Stage.SEED;
        }
        return waterings * 2 <= crop.growDays() ? Stage.SPROUT : Stage.BUD;
    }

    /** Bloomed for a flower, ripe for a vegetable. */
    boolean bloomed() {
        return waterings >= crop.growDays();
    }

    boolean wateredOn(LocalDate day) {
        return day.equals(lastWateredDay);
    }

    /** Whole days without water before {@code today}; today itself does not count until it is over. */
    int dryDays(LocalDate today) {
        LocalDate since = lastWateredDay == null ? plantedDay : lastWateredDay;
        return (int) Math.max(0, ChronoUnit.DAYS.between(since, today) - 1);
    }

    /** A bloomed crop needs no more water; anything else wilts and then dies when it stays dry. */
    boolean wilting(LocalDate today) {
        return !bloomed() && dryDays(today) >= GardenRules.DRY_DAYS_TO_WILT;
    }

    boolean dead(LocalDate today) {
        return !bloomed() && dryDays(today) >= GardenRules.DRY_DAYS_TO_DIE;
    }

    Plant wateredToday(LocalDate today) {
        return new Plant(bed, crop, seed, plantedDay, waterings + 1, today, composted);
    }

    /** Compost counts as days of growth, without watering the plant. */
    Plant withCompost() {
        return new Plant(bed, crop, seed, plantedDay, waterings + GardenRules.COMPOST_DAYS, lastWateredDay, true);
    }
}
