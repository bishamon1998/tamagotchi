package com.tamagotchi.pet;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Anything the basket holds and the market buys: crops from the garden and the forest's finds that have a price. A
 * poisonous mushroom or a forest plant goes only in the book, never in the basket, so it is not produce for sale.
 */
sealed interface Produce permits Crop, ForestFind {

    /** The name in the API and the database. */
    String id();

    /** What the market pays for one. */
    int price();

    /** Everything for sale, in the order the basket lists it: flowers, vegetables, then the forest's finds. */
    static Stream<Produce> all() {
        return Stream.concat(Crop.all(), ForestFind.all().filter(ForestFind::sellable));
    }

    static Optional<Produce> byId(String id) {
        return all().filter(produce -> produce.id().equals(id)).findFirst();
    }
}
