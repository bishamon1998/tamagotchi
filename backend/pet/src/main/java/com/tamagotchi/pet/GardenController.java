package com.tamagotchi.pet;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.tamagotchi.miniapp.TelegramUser;

/**
 * The signed-in user's garden. Every call answers with the whole garden, so the Mini App redraws the beds, seeds and
 * balance from one response. A flower is named only once it has bloomed: until then nobody knows what grows; a
 * vegetable is planted by name, so it is named from the start.
 */
@RestController
class GardenController {

    /**
     * {@code raining} says it rains today, which waters the beds outside. {@code supplies} are the trellises and compost
     * in hand and their prices at the market. {@code greenhouseBeds} lists the greenhouse's beds once it is bought;
     * until then {@code greenhousePrice} is what it costs (null after). {@code vegetableSeeds} maps each vegetable the user has seeds of to how many. {@code crops} is the catalogue of
     * everything that grows; {@code basket} maps each picked crop to how many are in
     * it; {@code vase} is the flower in the vase at home or null. {@code beds} lists only the beds the user has;
     * {@code bedPrice} is what the next one costs (null when all {@code maxBeds} are bought). {@code marketOpen} is
     * false while the pet sleeps: the market trades only by day. {@code finds} is the forest's catalogue, so the
     * market can price the mushrooms and berries in the basket.
     */
    record Garden(int coins, boolean marketOpen, boolean raining, Seeds seeds, Map<String, Integer> vegetableSeeds,
                  Supplies supplies, Integer greenhousePrice, List<Bed> greenhouseBeds, boolean freeSeed, Prices prices, List<CropInfo> crops,
                  List<FindInfo> finds, List<Bed> beds, Integer bedPrice, int maxBeds, Map<String, Integer> basket,
                  String vase, List<String> discovered) {

        static Garden of(GardenView view) {
            List<Bed> beds = IntStream.range(0, view.beds()).mapToObj(bed -> Bed.of(bed, view)).toList();
            boolean greenhouse = view.supplies().greenhouse();
            List<Bed> greenhouseBeds = greenhouse
                    ? IntStream.range(GardenRules.MAX_BEDS, GardenRules.ALL_BEDS).mapToObj(bed -> Bed.of(bed, view)).toList()
                    : List.of();
            Map<String, Integer> vegetableSeeds = new LinkedHashMap<>();
            view.vegetableSeeds().forEach((vegetable, count) -> vegetableSeeds.put(vegetable.id(), count));
            Map<String, Integer> basket = new LinkedHashMap<>();
            view.basket().forEach((produce, count) -> basket.put(produce.id(), count));
            return new Garden(view.coins(), view.marketOpen(), view.raining(), new Seeds(view.seeds().common(), view.seeds().rare()),
                    vegetableSeeds, Supplies.of(view.supplies()), greenhouse ? null : GardenRules.GREENHOUSE_PRICE,
                    greenhouseBeds,
                    view.freeSeedGiven(),
                    new Prices(SeedKind.COMMON.price(), SeedKind.RARE.price()), Crop.all().map(CropInfo::of).toList(),
                    FindInfo.all(), beds,
                    GardenService.nextBedPrice(view.beds()).stream().boxed().findFirst().orElse(null),
                    GardenRules.MAX_BEDS, basket,
                    view.vase() == null ? null : view.vase().id(),
                    view.discovered().stream().map(Flower::id).toList());
        }
    }

    record Seeds(int common, int rare) {
    }

    /** Trellises and bags of compost in hand, and what one more of each costs at the market. */
    record Supplies(int trellises, int compost, int trellisPrice, int compostPrice) {

        static Supplies of(GardenSupplies supplies) {
            return new Supplies(supplies.trellises(), supplies.compost(), Supply.TRELLIS.price(), Supply.COMPOST.price());
        }
    }

    record Prices(int common, int rare) {
    }

    /**
     * One crop in the catalogue: {@code kind} is flower or vegetable; {@code price} is what the market pays;
     * {@code seedPrice} is what planting a vegetable costs (null for flowers, which come from seed packets);
     * {@code rarity} is common, uncommon or rare for flowers (null for vegetables); {@code needs} lists what a vegetable
     * needs besides a seed: greenhouse, trellis or both.
     */
    record CropInfo(String id, String kind, int growDays, int price, Integer seedPrice, String rarity, List<String> needs) {

        static CropInfo of(Crop crop) {
            return switch (crop) {
                case Flower flower -> new CropInfo(flower.id(), "flower", flower.growDays(), flower.price(), null,
                        flower.rarity().name().toLowerCase(Locale.ROOT), List.of());
                case Vegetable vegetable -> new CropInfo(vegetable.id(), "vegetable", vegetable.growDays(),
                        vegetable.price(), vegetable.seedPrice(), null,
                        Arrays.stream(GrowingNeed.values()).filter(vegetable::needs).map(GrowingNeed::id).toList());
            };
        }
    }

    /** {@code plant} is null for an empty bed; {@code trellis} says a trellis stands on it. */
    record Bed(int bed, Growing plant, boolean trellis) {

        static Bed of(int bed, GardenView view) {
            Growing plant = view.plants().stream()
                    .filter(growing -> growing.bed() == bed)
                    .findFirst()
                    .map(growing -> Growing.of(growing, view))
                    .orElse(null);
            return new Bed(bed, plant, view.trellisBeds().contains(bed));
        }
    }

    /**
     * {@code stage} is seed, sprout, bud or bloom (ripe, for a vegetable); {@code crop} is null for a flower until it
     * blooms; {@code waterings} is how many days of growth it has had (watering or compost); {@code composted} says it
     * has had its compost.
     */
    record Growing(String stage, boolean wilting, boolean wateredToday, String crop, int waterings, boolean composted) {

        static Growing of(Plant plant, GardenView view) {
            boolean known = plant.bloomed() || plant.crop() instanceof Vegetable;
            return new Growing(plant.stage().name().toLowerCase(Locale.ROOT), plant.wilting(view.today()),
                    plant.wateredOn(view.today()), known ? plant.crop().id() : null, plant.waterings(), plant.composted());
        }
    }

    private final GardenService garden;

    GardenController(GardenService garden) {
        this.garden = garden;
    }

    /** The day's first visit also gives the free daily seed ({@code freeSeed} is true in that answer). */
    @GetMapping("/api/v1/garden")
    Garden garden(TelegramUser user) {
        return Garden.of(garden.visit(user.id()));
    }

    /** {@code kind} is a flower seed packet (common or rare) or a vegetable, whose seed is bought by name. */
    @PostMapping("/api/v1/garden/seeds/{kind}/purchase")
    Garden buySeed(TelegramUser user, @PathVariable String kind) {
        var seed = SeedKind.byId(kind);
        if (seed.isPresent()) {
            return Garden.of(garden.buySeed(user.id(), seed.get()));
        }
        return Garden.of(garden.buySeed(user.id(), vegetable(kind)));
    }

    @PostMapping("/api/v1/garden/greenhouse/purchase")
    Garden buyGreenhouse(TelegramUser user) {
        return Garden.of(garden.buyGreenhouse(user.id()));
    }

    /** {@code supply} is trellis or compost. */
    @PostMapping("/api/v1/garden/supplies/{supply}/purchase")
    Garden buySupply(TelegramUser user, @PathVariable String supply) {
        return Garden.of(garden.buySupply(user.id(), Supply.byId(supply)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown supply: " + supply))));
    }

    @PostMapping("/api/v1/garden/beds/{bed}/trellis")
    Garden putTrellis(TelegramUser user, @PathVariable int bed) {
        return Garden.of(garden.putTrellis(user.id(), bed));
    }

    @PostMapping("/api/v1/garden/beds/{bed}/compost")
    Garden compost(TelegramUser user, @PathVariable int bed) {
        return Garden.of(garden.compost(user.id(), bed));
    }

    @PostMapping("/api/v1/garden/beds/purchase")
    Garden buyBed(TelegramUser user) {
        return Garden.of(garden.buyBed(user.id()));
    }

    /** {@code kind} is a seed packet (common or rare) or a vegetable, planted from the user's seeds. */
    @PostMapping("/api/v1/garden/beds/{bed}/plant/{kind}")
    Garden plant(TelegramUser user, @PathVariable int bed, @PathVariable String kind) {
        var seed = SeedKind.byId(kind);
        if (seed.isPresent()) {
            return Garden.of(garden.plant(user.id(), bed, seed.get()));
        }
        return Garden.of(garden.plant(user.id(), bed, vegetable(kind)));
    }

    @PostMapping("/api/v1/garden/beds/{bed}/water")
    Garden water(TelegramUser user, @PathVariable int bed) {
        return Garden.of(garden.water(user.id(), bed));
    }

    @PostMapping("/api/v1/garden/beds/{bed}/pick")
    Garden pick(TelegramUser user, @PathVariable int bed) {
        return Garden.of(garden.pick(user.id(), bed));
    }

    /** Sells one picked flower or vegetable, or mushrooms and berries from the forest, at the market. */
    @PostMapping("/api/v1/garden/basket/{produce}/sale")
    Garden sell(TelegramUser user, @PathVariable String produce) {
        return Garden.of(garden.sell(user.id(), Produce.byId(produce)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not for sale: " + produce))));
    }

    /** Puts one picked flower in the vase at home; vegetables do not go in a vase. */
    @PutMapping("/api/v1/garden/vase/{flower}")
    Garden putInVase(TelegramUser user, @PathVariable String flower) {
        return Garden.of(garden.putInVase(user.id(), flower(flower)));
    }

    private static Flower flower(String flower) {
        return Flower.byId(flower)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown flower: " + flower));
    }

    private static Vegetable vegetable(String kind) {
        return Vegetable.byId(kind)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown seed: " + kind));
    }
}
