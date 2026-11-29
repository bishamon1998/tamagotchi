package com.tamagotchi.pet;

/** Whether the user has bought the greenhouse, and the trellises and bags of compost they have in hand. */
record GardenSupplies(boolean greenhouse, int trellises, int compost) {

    int count(Supply supply) {
        return supply == Supply.TRELLIS ? trellises : compost;
    }
}
