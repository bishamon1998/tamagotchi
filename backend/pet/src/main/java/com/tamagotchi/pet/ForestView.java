package com.tamagotchi.pet;

import java.util.List;
import java.util.Set;

/** The forest as the user sees it now: the mushrooms still standing today, the ones found so far and the rain. */
record ForestView(List<MushroomSpot> standing, Set<Mushroom> discovered, boolean raining) {
}
