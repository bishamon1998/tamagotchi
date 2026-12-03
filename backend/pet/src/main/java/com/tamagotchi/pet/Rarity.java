package com.tamagotchi.pet;

import java.util.random.RandomGenerator;

/**
 * How rare a flower or a forest find is: seed packets and the forest pick a rarity first by their odds, then one of that
 * rarity.
 */
enum Rarity {
    COMMON,
    UNCOMMON,
    RARE;

    /** Picks a rarity by its chances out of 100, listed from common to rare. */
    static Rarity roll(int[] odds, RandomGenerator random) {
        int roll = random.nextInt(100);
        Rarity[] rarities = values();
        int index = 0;
        while (index < rarities.length - 1 && roll >= odds[index]) {
            roll -= odds[index];
            index++;
        }
        return rarities[index];
    }
}
