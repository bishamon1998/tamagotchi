package com.tamagotchi.pet;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Stores each user's seeds, vase, beds, basket of picked produce and the flowers they have discovered. */
@Repository
class GardenRepository {

    private final JdbcClient jdbc;

    GardenRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** The user's seeds, locked until the transaction ends; opens an empty garden on first use. */
    SeedStore lockSeeds(long userId) {
        jdbc.sql(GardenSql.CREATE_IF_MISSING).param("userId", userId).update();
        return jdbc.sql(GardenSql.FIND_FOR_UPDATE)
                .param("userId", userId)
                .query((row, rowNumber) -> new SeedStore(row.getInt("common_seeds"), row.getInt("rare_seeds"),
                        toDay(row.getDate("free_seed_day"))))
                .single();
    }

    void saveSeeds(long userId, SeedStore seeds) {
        jdbc.sql(GardenSql.SAVE)
                .param("userId", userId)
                .param("commonSeeds", seeds.common())
                .param("rareSeeds", seeds.rare())
                .param("freeSeedDay", toDate(seeds.freeSeedDay()), Types.DATE)
                .update();
    }

    /** The vegetable seeds the user has, in catalogue order. */
    Map<Vegetable, Integer> vegetableSeeds(long userId) {
        Map<String, Integer> counts = new HashMap<>();
        jdbc.sql(GardenSql.FIND_VEGETABLE_SEEDS)
                .param("userId", userId)
                .query((row, rowNumber) -> Map.entry(row.getString("vegetable"), row.getInt("count")))
                .list()
                .forEach(entry -> counts.put(entry.getKey(), entry.getValue()));
        Map<Vegetable, Integer> seeds = new LinkedHashMap<>();
        for (Vegetable vegetable : Vegetable.values()) {
            if (counts.containsKey(vegetable.id())) {
                seeds.put(vegetable, counts.get(vegetable.id()));
            }
        }
        return seeds;
    }

    void addVegetableSeeds(long userId, Vegetable vegetable, int count) {
        jdbc.sql(GardenSql.ADD_VEGETABLE_SEED)
                .param("userId", userId)
                .param("vegetable", vegetable.id())
                .param("count", count)
                .update();
    }

    /** Takes one seed of the vegetable; false when the user has none. */
    boolean takeVegetableSeed(long userId, Vegetable vegetable) {
        return jdbc.sql(GardenSql.TAKE_VEGETABLE_SEED)
                .param("userId", userId)
                .param("vegetable", vegetable.id())
                .update() == 1;
    }

    /** How many beds the user has. */
    int beds(long userId) {
        return jdbc.sql(GardenSql.FIND_BEDS).param("userId", userId).query(Integer.class).single();
    }

    void addBed(long userId) {
        jdbc.sql(GardenSql.ADD_BED).param("userId", userId).update();
    }

    List<Plant> plants(long userId) {
        return jdbc.sql(GardenSql.FIND_PLANTS).param("userId", userId).query(GardenRepository::plant).list();
    }

    void plant(long userId, Plant plant) {
        jdbc.sql(GardenSql.PLANT)
                .param("userId", userId)
                .param("bed", plant.bed())
                .param("crop", plant.crop().id())
                .param("seed", plant.seed() == null ? null : plant.seed().id(), Types.VARCHAR)
                .param("plantedDay", Date.valueOf(plant.plantedDay()))
                .update();
    }

    void water(long userId, Plant plant) {
        jdbc.sql(GardenSql.WATER)
                .param("userId", userId)
                .param("bed", plant.bed())
                .param("waterings", plant.waterings())
                .param("lastWateredDay", Date.valueOf(plant.lastWateredDay()))
                .update();
    }

    void compost(long userId, Plant plant) {
        jdbc.sql(GardenSql.COMPOST)
                .param("userId", userId)
                .param("bed", plant.bed())
                .param("waterings", plant.waterings())
                .update();
    }

    GardenSupplies supplies(long userId) {
        return jdbc.sql(GardenSql.FIND_SUPPLIES)
                .param("userId", userId)
                .query((row, rowNumber) -> new GardenSupplies(row.getBoolean("greenhouse"), row.getInt("trellises"),
                        row.getInt("compost")))
                .single();
    }

    void buyGreenhouse(long userId) {
        jdbc.sql(GardenSql.BUY_GREENHOUSE).param("userId", userId).update();
    }

    /** Adds (or with a negative change, uses up) supplies in hand. */
    void addSupplies(long userId, Supply supply, int change) {
        String sql = supply == Supply.TRELLIS ? GardenSql.ADD_TRELLISES : GardenSql.ADD_COMPOST;
        jdbc.sql(sql).param("userId", userId).param("change", change).update();
    }

    /** The beds that have a trellis on them. */
    Set<Integer> trellisBeds(long userId) {
        return new TreeSet<>(jdbc.sql(GardenSql.FIND_TRELLIS_BEDS).param("userId", userId).query(Integer.class).list());
    }

    void putTrellis(long userId, int bed) {
        jdbc.sql(GardenSql.PUT_TRELLIS).param("userId", userId).param("bed", bed).update();
    }

    void clearBed(long userId, int bed) {
        jdbc.sql(GardenSql.CLEAR_BED).param("userId", userId).param("bed", bed).update();
    }

    Set<Flower> discovered(long userId) {
        Set<Flower> flowers = EnumSet.noneOf(Flower.class);
        jdbc.sql(GardenSql.FIND_DISCOVERED)
                .param("userId", userId)
                .query((row, rowNumber) -> row.getString("flower"))
                .list()
                .forEach(id -> Flower.byId(id).ifPresent(flowers::add));
        return flowers;
    }

    void discover(long userId, Flower flower, Instant at) {
        jdbc.sql(GardenSql.DISCOVER)
                .param("userId", userId)
                .param("flower", flower.id())
                .param("discoveredAt", Timestamp.from(at))
                .update();
    }

    /** The flower in the vase at home, if any. */
    Optional<Flower> vase(long userId) {
        String id = jdbc.sql(GardenSql.FIND_VASE).param("userId", userId).query(String.class).optional().orElse(null);
        return id == null ? Optional.empty() : Flower.byId(id);
    }

    void putInVase(long userId, Flower flower) {
        jdbc.sql(GardenSql.SET_VASE).param("userId", userId).param("flower", flower.id()).update();
    }

    /** Picked produce in the basket and how many of each, in catalogue order: flowers, vegetables, then the forest's finds. */
    Map<Produce, Integer> basket(long userId) {
        Map<String, Integer> counts = new HashMap<>();
        jdbc.sql(GardenSql.FIND_BASKET)
                .param("userId", userId)
                .query((row, rowNumber) -> Map.entry(row.getString("crop"), row.getInt("count")))
                .list()
                .forEach(entry -> counts.put(entry.getKey(), entry.getValue()));
        Map<Produce, Integer> basket = new LinkedHashMap<>();
        Produce.all().filter(item -> counts.containsKey(item.id())).forEach(item -> basket.put(item, counts.get(item.id())));
        return basket;
    }

    void addToBasket(long userId, Produce crop) {
        jdbc.sql(GardenSql.ADD_TO_BASKET).param("userId", userId).param("crop", crop.id()).update();
    }

    /** Takes one of the produce out of the basket; false when there is none. */
    boolean takeFromBasket(long userId, Produce crop) {
        return jdbc.sql(GardenSql.TAKE_FROM_BASKET).param("userId", userId).param("crop", crop.id()).update() == 1;
    }

    private static Plant plant(ResultSet row, int rowNumber) throws SQLException {
        return new Plant(
                row.getInt("bed"),
                Crop.byId(row.getString("crop")).orElseThrow(),
                row.getString("seed") == null ? null : SeedKind.byId(row.getString("seed")).orElseThrow(),
                row.getDate("planted_day").toLocalDate(),
                row.getInt("waterings"),
                toDay(row.getDate("last_watered_day")),
                row.getBoolean("composted"));
    }

    private static LocalDate toDay(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private static Date toDate(LocalDate day) {
        return day == null ? null : Date.valueOf(day);
    }
}
