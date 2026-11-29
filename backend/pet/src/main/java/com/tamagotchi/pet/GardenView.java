package com.tamagotchi.pet;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The garden as the user sees it now: their coins, flower seed packets and vegetable seeds, whether this visit brought the free daily seed, the
 * living plants, the picked crops in the basket, the flower in the vase at home ({@code null} if none) and the
 * flowers already discovered. {@code beds} is how many beds the user has; {@code today} is the game day the plants are
 * judged on; {@code marketOpen} is false while the pet sleeps.
 */
record GardenView(int coins, int beds, boolean marketOpen, SeedStore seeds, Map<Vegetable, Integer> vegetableSeeds,
                  boolean freeSeedGiven, List<Plant> plants, Map<Produce, Integer> basket,
                  Flower vase, Set<Flower> discovered, LocalDate today) {
}
