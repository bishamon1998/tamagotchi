package com.tamagotchi.pet;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Anything the basket holds and the market buys: crops from the garden and edible mushrooms from the forest. A
 * poisonous mushroom goes only in the book, never in the basket, so it is not produce for sale.
 */
sealed interface Produce permits Crop, Mushroom {

    /** The name in the API and the database. */
    String id();

    /** What the market pays for one. */
    int price();

    /** Everything for sale, in the order the basket lists it: flowers, vegetables, then mushrooms. */
    static Stream<Produce> all() {
        return Stream.concat(Crop.all(), Mushroom.edible());
    }

    static Optional<Produce> byId(String id) {
        return all().filter(produce -> produce.id().equals(id)).findFirst();
    }
}
