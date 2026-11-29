package com.tamagotchi.pet;

import java.util.List;
import java.util.Set;

/** The forest as the user sees it now: the mushrooms still standing today and the ones found so far. */
record ForestView(List<MushroomSpot> standing, Set<Mushroom> discovered) {
}
