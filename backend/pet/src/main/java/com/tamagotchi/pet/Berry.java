package com.tamagotchi.pet;

import java.util.Locale;

/**
 * Wild berries that ripen in the forest's undergrowth, with their rarity and what the market pays for a handful. A new
 * berry needs only a line here, its art and its name in the Mini App.
 */
enum Berry implements ForestFind {
    BEARBERRY(Rarity.COMMON, 5),
    BLACK_CROWBERRY(Rarity.COMMON, 5),
    BILBERRY(Rarity.COMMON, 6),
    LINGONBERRY(Rarity.COMMON, 6),
    CRANBERRY(Rarity.COMMON, 7),
    WILD_STRAWBERRY(Rarity.COMMON, 7),
    BUNCHBERRY(Rarity.UNCOMMON, 12),
    SALAL(Rarity.UNCOMMON, 13),
    STONE_BRAMBLE(Rarity.UNCOMMON, 14),
    CLOUDBERRY(Rarity.RARE, 35);

    private final Rarity rarity;
    private final int price;

    Berry(Rarity rarity, int price) {
        this.rarity = rarity;
        this.price = price;
    }

    @Override
    public Kind kind() {
        return Kind.BERRY;
    }

    @Override
    public Rarity rarity() {
        return rarity;
    }

    @Override
    public Habitat habitat() {
        return Habitat.UNDERGROWTH;
    }

    @Override
    public int price() {
        return price;
    }

    @Override
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
