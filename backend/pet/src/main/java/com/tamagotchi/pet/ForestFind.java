package com.tamagotchi.pet;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Anything that comes up in the forest and goes in its book: a mushroom, a wild berry or a forest plant. Each grows only
 * where it does in a real forest; the market buys only what has a price.
 */
sealed interface ForestFind extends Produce permits Mushroom, Berry, ForestPlant {

    /** What sort of find it is, so the Mini App can say where it went. */
    enum Kind {
        MUSHROOM,
        BERRY,
        PLANT
    }

    Kind kind();

    Rarity rarity();

    /** Where it grows: it comes up only on spots of this kind. */
    Habitat habitat();

    /** Poisonous: it goes in the book but not in the basket. Only some mushrooms are. */
    default boolean poisonous() {
        return false;
    }

    /** Whether the market buys it, so picking it also puts it in the basket. */
    default boolean sellable() {
        return price() > 0;
    }

    /** Every find, in the order of the book: mushrooms, berries, then plants. */
    static Stream<ForestFind> all() {
        return Stream.of(Mushroom.values(), Berry.values(), ForestPlant.values()).flatMap(Stream::of);
    }

    static List<ForestFind> of(Rarity rarity) {
        return all().filter(find -> find.rarity() == rarity).toList();
    }

    static Optional<ForestFind> byId(String id) {
        return all().filter(find -> find.id().equals(id)).findFirst();
    }
}
