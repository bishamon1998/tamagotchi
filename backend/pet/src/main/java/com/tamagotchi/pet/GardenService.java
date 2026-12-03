package com.tamagotchi.pet;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.random.RandomGenerator;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * The garden: flower seed packets (one free a day, more for coins) and vegetable seeds bought at the market, planting,
 * daily watering (rain waters the beds outside), picking bloomed flowers into the basket, and selling them at the market
 * or putting one in the vase at home. Plants that stayed dry too long die and free their bed. Three beds come free and
 * more are bought with coins; the greenhouse adds beds of its own for heat-loving vegetables. Trellises and compost come
 * from the market. Every change locks the wallet first and the garden second, always in that order, so two requests
 * cannot deadlock. Refusals are 409 Conflict, including a bed not bought yet; a bed beyond the largest garden is 404.
 */
@Service
class GardenService {

    private final GardenRepository garden;
    private final WalletService wallets;
    private final PetRepository pets;
    private final Weather weather;
    private final RandomGenerator random;
    private final Clock clock;

    GardenService(GardenRepository garden, WalletService wallets, PetRepository pets, Weather weather,
                  RandomGenerator gardenRandom, Clock clock) {
        this.garden = garden;
        this.wallets = wallets;
        this.pets = pets;
        this.weather = weather;
        this.random = gardenRandom;
        this.clock = clock;
    }

    @Transactional
    GardenView visit(long userId) {
        wallets.lock(userId);
        return view(userId, clock.instant());
    }

    @Transactional
    GardenView buySeed(long userId, SeedKind kind) {
        Instant now = clock.instant();
        requireMarketOpen(userId, now);
        wallets.spend(userId, kind.price(), CoinReason.SEEDS, kind.id(), now);
        SeedStore seeds = garden.lockSeeds(userId);
        garden.saveSeeds(userId, seeds.plus(kind, 1));
        return view(userId, now);
    }

    /** Buys one seed of the vegetable at the market, to plant later. */
    @Transactional
    GardenView buySeed(long userId, Vegetable vegetable) {
        Instant now = clock.instant();
        requireMarketOpen(userId, now);
        wallets.spend(userId, vegetable.seedPrice(), CoinReason.SEEDS, vegetable.id(), now);
        garden.lockSeeds(userId);
        garden.addVegetableSeeds(userId, vegetable, 1);
        return view(userId, now);
    }

    /** Buys a trellis or a bag of compost at the market, to use later. */
    @Transactional
    GardenView buySupply(long userId, Supply supply) {
        Instant now = clock.instant();
        requireMarketOpen(userId, now);
        wallets.spend(userId, supply.price(), CoinReason.SUPPLIES, supply.id(), now);
        garden.lockSeeds(userId);
        garden.addSupplies(userId, supply, 1);
        return view(userId, now);
    }

    /** Buys the greenhouse, which opens its own beds. */
    @Transactional
    GardenView buyGreenhouse(long userId) {
        Instant now = clock.instant();
        wallets.lock(userId);
        garden.lockSeeds(userId);
        if (garden.supplies(userId).greenhouse()) {
            throw conflict("The greenhouse is bought already");
        }
        wallets.spend(userId, GardenRules.GREENHOUSE_PRICE, CoinReason.GREENHOUSE, "greenhouse", now);
        garden.buyGreenhouse(userId);
        return view(userId, now);
    }

    /** Puts one of the user's trellises on the bed, for good. */
    @Transactional
    GardenView putTrellis(long userId, int bed) {
        Instant now = clock.instant();
        wallets.lock(userId);
        garden.lockSeeds(userId);
        requireBed(userId, bed);
        if (garden.trellisBeds(userId).contains(bed)) {
            throw conflict("The bed has a trellis already");
        }
        useSupply(userId, Supply.TRELLIS);
        garden.putTrellis(userId, bed);
        return view(userId, now);
    }

    /** Gives a growing plant one bag of compost: it grows as if watered one more day. Once per plant. */
    @Transactional
    GardenView compost(long userId, int bed) {
        Instant now = clock.instant();
        wallets.lock(userId);
        garden.lockSeeds(userId);
        requireBed(userId, bed);
        Plant plant = livingPlant(userId, bed, GameDay.of(now)).orElseThrow(() -> conflict("Nothing grows in this bed"));
        if (plant.bloomed() || plant.composted()) {
            throw conflict("This plant needs no compost");
        }
        useSupply(userId, Supply.COMPOST);
        Plant composted = plant.withCompost();
        garden.compost(userId, composted);
        if (composted.bloomed() && composted.crop() instanceof Flower flower) {
            garden.discover(userId, flower, now);
        }
        return view(userId, now);
    }

    /** Buys the next bed, at the price for how many the user already has. */
    @Transactional
    GardenView buyBed(long userId) {
        Instant now = clock.instant();
        wallets.lock(userId);
        garden.lockSeeds(userId);
        int beds = garden.beds(userId);
        int price = nextBedPrice(beds).orElseThrow(() -> conflict("The garden has every bed already"));
        wallets.spend(userId, price, CoinReason.BED, Integer.toString(beds + 1), now);
        garden.addBed(userId);
        return view(userId, now);
    }

    /** What the next bed costs, or empty when the garden has room for no more. */
    static OptionalInt nextBedPrice(int beds) {
        return beds < GardenRules.MAX_BEDS
                ? OptionalInt.of(GardenRules.BED_PRICES[beds - GardenRules.FREE_BEDS])
                : OptionalInt.empty();
    }

    /** Plants a seed of the kind in an empty bed; which flower it becomes is decided now and shown only at bloom. */
    @Transactional
    GardenView plant(long userId, int bed, SeedKind kind) {
        Instant now = clock.instant();
        wallets.lock(userId);
        SeedStore seeds = garden.lockSeeds(userId);
        requireEmptyBed(userId, bed, GameDay.of(now));
        if (seeds.count(kind) == 0) {
            throw conflict("No seeds of this kind");
        }
        garden.saveSeeds(userId, seeds.plus(kind, -1));
        garden.plant(userId, new Plant(bed, kind.grow(random), kind, GameDay.of(now), 0, null, false));
        return view(userId, now);
    }

    /** Plants one of the user's seeds of the vegetable in an empty bed; the user sees what grows from the start. */
    @Transactional
    GardenView plant(long userId, int bed, Vegetable vegetable) {
        Instant now = clock.instant();
        wallets.lock(userId);
        garden.lockSeeds(userId);
        requireEmptyBed(userId, bed, GameDay.of(now));
        if (vegetable.needs(GrowingNeed.GREENHOUSE) && !GardenRules.inGreenhouse(bed)) {
            throw conflict("This vegetable grows only in the greenhouse");
        }
        if (vegetable.needs(GrowingNeed.TRELLIS) && !garden.trellisBeds(userId).contains(bed)) {
            throw conflict("This vegetable needs a trellis");
        }
        if (!garden.takeVegetableSeed(userId, vegetable)) {
            throw conflict("No seeds of this vegetable");
        }
        garden.plant(userId, new Plant(bed, vegetable, null, GameDay.of(now), 0, null, false));
        return view(userId, now);
    }

    /** Waters a growing plant once a game day; the watering that completes its growth makes it bloom or ripen. */
    @Transactional
    GardenView water(long userId, int bed) {
        Instant now = clock.instant();
        LocalDate today = GameDay.of(now);
        wallets.lock(userId);
        garden.lockSeeds(userId);
        requireBed(userId, bed);
        Plant plant = livingPlant(userId, bed, today).orElseThrow(() -> conflict("Nothing grows in this bed"));
        if (plant.bloomed()) {
            throw conflict("A bloomed flower needs no water");
        }
        if (plant.wateredOn(today)) {
            throw conflict("Already watered today");
        }
        Plant watered = plant.wateredToday(today);
        garden.water(userId, watered);
        if (watered.bloomed() && watered.crop() instanceof Flower flower) {
            garden.discover(userId, flower, now);
        }
        return view(userId, now);
    }

    /** Picks a bloomed flower or ripe vegetable into the basket and frees the bed. */
    @Transactional
    GardenView pick(long userId, int bed) {
        Instant now = clock.instant();
        wallets.lock(userId);
        garden.lockSeeds(userId);
        requireBed(userId, bed);
        Plant plant = livingPlant(userId, bed, GameDay.of(now))
                .filter(Plant::bloomed)
                .orElseThrow(() -> conflict("Nothing to pick in this bed"));
        garden.addToBasket(userId, plant.crop());
        garden.clearBed(userId, bed);
        return view(userId, now);
    }

    /** Sells one flower, vegetable, mushroom or berry from the basket at the market, at its price. */
    @Transactional
    GardenView sell(long userId, Produce produce) {
        Instant now = clock.instant();
        requireMarketOpen(userId, now);
        wallets.lock(userId);
        garden.lockSeeds(userId);
        if (!garden.takeFromBasket(userId, produce)) {
            throw conflict("Nothing like this in the basket");
        }
        wallets.grant(userId, produce.price(), CoinReason.FLOWERS, now);
        return view(userId, now);
    }

    /** Puts one flower from the basket in the vase at home, in place of the one there before. */
    @Transactional
    GardenView putInVase(long userId, Flower flower) {
        Instant now = clock.instant();
        requireMarketOpen(userId, now);
        wallets.lock(userId);
        garden.lockSeeds(userId);
        if (!garden.takeFromBasket(userId, flower)) {
            throw conflict("No such flower in the basket");
        }
        garden.putInVase(userId, flower);
        return view(userId, now);
    }

    /** Hands out the free daily seed, clears dead plants and reads the garden. Call with the wallet locked. */
    private GardenView view(long userId, Instant now) {
        LocalDate today = GameDay.of(now);
        SeedStore seeds = garden.lockSeeds(userId);
        boolean freeSeed = !seeds.freeSeedTakenOn(today);
        if (freeSeed) {
            seeds = seeds.withFreeSeed(today);
            garden.saveSeeds(userId, seeds);
        }
        boolean raining = weather.rainsOn(today);
        List<Plant> living = new ArrayList<>();
        for (Plant plant : garden.plants(userId)) {
            if (plant.dead(today)) {
                garden.clearBed(userId, plant.bed());
            } else if (raining && !GardenRules.inGreenhouse(plant.bed()) && !plant.bloomed() && !plant.wateredOn(today)) {
                living.add(rainOn(userId, plant, today, now));
            } else {
                living.add(plant);
            }
        }
        return new GardenView(wallets.coins(userId), garden.beds(userId), !pets.asleepAt(userId, now), raining,
                garden.supplies(userId), garden.trellisBeds(userId), seeds, garden.vegetableSeeds(userId), freeSeed, living, garden.basket(userId),
                garden.vase(userId).orElse(null), garden.discovered(userId), today);
    }

    /** Rain waters a plant outside as a watering can would. */
    private Plant rainOn(long userId, Plant plant, LocalDate today, Instant now) {
        Plant watered = plant.wateredToday(today);
        garden.water(userId, watered);
        if (watered.bloomed() && watered.crop() instanceof Flower flower) {
            garden.discover(userId, flower, now);
        }
        return watered;
    }

    /** Takes one of the supply from the user's hands (409 Conflict when they have none). Call with the garden locked. */
    private void useSupply(long userId, Supply supply) {
        if (garden.supplies(userId).count(supply) == 0) {
            throw conflict("No " + supply.id() + " in hand");
        }
        garden.addSupplies(userId, supply, -1);
    }

    /** The market trades by day: while the pet sleeps it is closed (409 Conflict). */
    private void requireMarketOpen(long userId, Instant now) {
        if (pets.asleepAt(userId, now)) {
            throw conflict("The market is closed while the pet sleeps");
        }
    }

    /** Call with the garden locked. */
    private void requireEmptyBed(long userId, int bed, LocalDate today) {
        requireBed(userId, bed);
        if (livingPlant(userId, bed, today).isPresent()) {
            throw conflict("The bed is taken");
        }
    }

    private Optional<Plant> livingPlant(long userId, int bed, LocalDate today) {
        return garden.plants(userId).stream()
                .filter(plant -> plant.bed() == bed && !plant.dead(today))
                .findFirst();
    }

    /** Call with the garden locked. */
    private void requireBed(long userId, int bed) {
        if (bed < 0 || bed >= GardenRules.ALL_BEDS) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such bed: " + bed);
        }
        if (GardenRules.inGreenhouse(bed) ? !garden.supplies(userId).greenhouse() : bed >= garden.beds(userId)) {
            throw conflict("This bed is not bought yet");
        }
    }

    private static ResponseStatusException conflict(String reason) {
        return new ResponseStatusException(HttpStatus.CONFLICT, reason);
    }
}
