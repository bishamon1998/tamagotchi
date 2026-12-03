package com.tamagotchi.pet;

import java.util.Locale;

/**
 * Mushrooms that come up in the forest, with their rarity (how often they appear), where they grow as they do in a
 * real forest (on the ground, or on trunks and the fallen log) and what the market pays for one. A poisonous one is
 * never bought: picking it only adds it to the book. A new mushroom needs only a line here, its art and its name in
 * the Mini App.
 */
enum Mushroom implements ForestFind {
    SHAGGY_INKCAP(Rarity.COMMON, Habitat.GROUND, 4),
    PUFFBALL(Rarity.COMMON, Habitat.GROUND, 4),
    EARTHSTAR(Rarity.COMMON, Habitat.GROUND, 5),
    AMETHYST_DECEIVER(Rarity.COMMON, Habitat.GROUND, 5),
    ORANGE_PEEL_FUNGUS(Rarity.COMMON, Habitat.GROUND, 5),
    SLIPPERY_JACK(Rarity.COMMON, Habitat.GROUND, 5),
    PARASOL(Rarity.COMMON, Habitat.GROUND, 6),
    BIRDS_NEST_FUNGUS(Rarity.COMMON, Habitat.GROUND, 6),
    SCARLET_ELF_CUP(Rarity.COMMON, Habitat.GROUND, 6),
    GREENCRACKED_BRITTLEGILL(Rarity.COMMON, Habitat.GROUND, 6),
    SAFFRON_MILK_CAP(Rarity.COMMON, Habitat.GROUND, 7),
    CHANTERELLE(Rarity.COMMON, Habitat.GROUND, 8),
    BAY_BOLETE(Rarity.COMMON, Habitat.GROUND, 8),
    TURKEY_TAIL(Rarity.COMMON, Habitat.WOOD, 4),
    BIRCH_POLYPORE(Rarity.COMMON, Habitat.WOOD, 4),
    OYSTER(Rarity.COMMON, Habitat.WOOD, 5),
    VELVET_SHANK(Rarity.COMMON, Habitat.WOOD, 5),
    WITCHES_BUTTER(Rarity.COMMON, Habitat.WOOD, 5),
    ENOKI(Rarity.COMMON, Habitat.WOOD, 6),
    ARTIST_CONK(Rarity.COMMON, Habitat.WOOD, 6),
    FLY_AGARIC(Rarity.UNCOMMON, Habitat.GROUND, 0, true),
    BLACK_SADDLE(Rarity.UNCOMMON, Habitat.GROUND, 12),
    CORAL_FUNGUS(Rarity.UNCOMMON, Habitat.GROUND, 14),
    YELLOWFOOT(Rarity.UNCOMMON, Habitat.GROUND, 14),
    SCARLET_WAXCAP(Rarity.UNCOMMON, Habitat.GROUND, 14),
    AMETHYST_CORAL(Rarity.UNCOMMON, Habitat.GROUND, 15),
    PARROT_WAXCAP(Rarity.UNCOMMON, Habitat.GROUND, 15),
    BLACK_TRUMPET(Rarity.UNCOMMON, Habitat.GROUND, 16),
    VIOLET_WEBCAP(Rarity.UNCOMMON, Habitat.GROUND, 16),
    INDIGO_MILK_CAP(Rarity.UNCOMMON, Habitat.GROUND, 18),
    CAULIFLOWER_FUNGUS(Rarity.UNCOMMON, Habitat.GROUND, 20),
    MOREL(Rarity.UNCOMMON, Habitat.GROUND, 22),
    GREEN_ELF_CUP(Rarity.UNCOMMON, Habitat.WOOD, 15),
    BEEFSTEAK_FUNGUS(Rarity.UNCOMMON, Habitat.WOOD, 16),
    SHIITAKE(Rarity.UNCOMMON, Habitat.WOOD, 17),
    LIONS_MANE(Rarity.UNCOMMON, Habitat.WOOD, 18),
    CHICKEN_OF_THE_WOODS(Rarity.UNCOMMON, Habitat.WOOD, 18),
    MAITAKE(Rarity.UNCOMMON, Habitat.WOOD, 20),
    PORCINI(Rarity.RARE, Habitat.GROUND, 40),
    CAESARS_MUSHROOM(Rarity.RARE, Habitat.GROUND, 45),
    MATSUTAKE(Rarity.RARE, Habitat.GROUND, 50);

    private final Rarity rarity;
    private final Habitat habitat;
    private final int price;
    private final boolean poisonous;

    Mushroom(Rarity rarity, Habitat habitat, int price) {
        this(rarity, habitat, price, false);
    }

    Mushroom(Rarity rarity, Habitat habitat, int price, boolean poisonous) {
        this.rarity = rarity;
        this.habitat = habitat;
        this.price = price;
        this.poisonous = poisonous;
    }

    @Override
    public Kind kind() {
        return Kind.MUSHROOM;
    }

    @Override
    public Rarity rarity() {
        return rarity;
    }

    @Override
    public Habitat habitat() {
        return habitat;
    }

    @Override
    public boolean poisonous() {
        return poisonous;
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
