package com.tamagotchi.pet;

import java.util.Locale;

/**
 * Wild plants of the forest's undergrowth. They are found for the book only: the market does not buy them, so a rare
 * one is worth finding for the collection alone. A new plant needs only a line here, its art and its name in the Mini
 * App.
 */
enum ForestPlant implements ForestFind {
    FERN(Rarity.COMMON),
    HORSETAIL(Rarity.COMMON),
    WOOD_SORREL(Rarity.COMMON),
    SWEET_WOODRUFF(Rarity.COMMON),
    RAMSONS(Rarity.COMMON),
    STARFLOWER(Rarity.COMMON),
    HEATHER(Rarity.COMMON),
    WOOD_AVENS(Rarity.COMMON),
    FOAMFLOWER(Rarity.COMMON),
    SOLOMONS_SEAL(Rarity.COMMON),
    FALSE_SOLOMONS_SEAL(Rarity.COMMON),
    HEPATICA(Rarity.UNCOMMON),
    MARSH_MARIGOLD(Rarity.UNCOMMON),
    TWINFLOWER(Rarity.UNCOMMON),
    LABRADOR_TEA(Rarity.UNCOMMON),
    BOG_ROSEMARY(Rarity.UNCOMMON),
    MAYAPPLE(Rarity.UNCOMMON),
    TRILLIUM(Rarity.UNCOMMON),
    BLUE_COHOSH(Rarity.UNCOMMON),
    HERB_PARIS(Rarity.UNCOMMON),
    TWINLEAF(Rarity.UNCOMMON),
    SUNDEW(Rarity.RARE);

    private final Rarity rarity;

    ForestPlant(Rarity rarity) {
        this.rarity = rarity;
    }

    @Override
    public Kind kind() {
        return Kind.PLANT;
    }

    @Override
    public Rarity rarity() {
        return rarity;
    }

    @Override
    public Habitat habitat() {
        return Habitat.UNDERGROWTH;
    }

    /** Never bought: a plant goes only in the book. */
    @Override
    public int price() {
        return 0;
    }

    @Override
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
