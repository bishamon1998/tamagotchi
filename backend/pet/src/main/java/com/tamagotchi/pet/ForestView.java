package com.tamagotchi.pet;

import java.util.List;
import java.util.Set;

/** The forest as the user sees it now: the finds still standing today, the ones found so far and the rain. */
record ForestView(List<FindSpot> standing, Set<ForestFind> discovered, boolean raining) {
}
