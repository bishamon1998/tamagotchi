package com.tamagotchi.pet;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * The forest: every game day a few mushrooms come up on the clearing, in place of yesterday's. Picking one adds it to
 * the book and, unless it is poisonous, to the garden's basket for the market. Rain brings more mushrooms. Picking locks the garden (for the
 * basket) before the forest, so it cannot deadlock with the garden's own changes.
 */
@Service
class ForestService {

    private final ForestRepository forest;
    private final GardenRepository garden;
    private final Weather weather;
    private final RandomGenerator random;
    private final Clock clock;

    ForestService(ForestRepository forest, GardenRepository garden, Weather weather, RandomGenerator gardenRandom,
                  Clock clock) {
        this.forest = forest;
        this.garden = garden;
        this.weather = weather;
        this.random = gardenRandom;
        this.clock = clock;
    }

    @Transactional
    ForestView visit(long userId) {
        LocalDate today = GameDay.of(clock.instant());
        growToday(userId, today);
        return view(userId, today);
    }

    /** Picks the mushroom on the spot: 404 for a spot the forest does not have, 409 when nothing stands there. */
    @Transactional
    ForestView pick(long userId, int spot) {
        if (spot < 0 || spot >= ForestRules.SPOTS) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such spot: " + spot);
        }
        Instant now = clock.instant();
        garden.lockSeeds(userId);
        LocalDate today = GameDay.of(now);
        growToday(userId, today);
        Mushroom mushroom = forest.standing(userId).stream()
                .filter(standing -> standing.spot() == spot)
                .map(MushroomSpot::mushroom)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Nothing grows on this spot"));
        forest.pick(userId, spot);
        forest.discover(userId, mushroom, now);
        if (!mushroom.poisonous()) {
            garden.addToBasket(userId, mushroom);
        }
        return view(userId, today);
    }

    /** Locks the forest and, on the day's first visit, brings up the day's mushrooms. */
    private void growToday(long userId, LocalDate today) {
        if (!today.equals(forest.lockGrownDay(userId))) {
            forest.regrow(userId, today, grow(weather.rainsOn(today)));
        }
    }

    /**
     * A few mushrooms (one more after rain), each of a rarity by the forest's odds, on a random free spot where that mushroom grows (the
     * ground or wood). The spots of each kind are few, so a mushroom with no free spot left does not come up.
     */
    private List<MushroomSpot> grow(boolean raining) {
        int count = ForestRules.FEWEST_MUSHROOMS
                + random.nextInt(ForestRules.MOST_MUSHROOMS - ForestRules.FEWEST_MUSHROOMS + 1)
                + (raining ? ForestRules.RAIN_EXTRA_MUSHROOMS : 0);
        List<Integer> free = new ArrayList<>(IntStream.range(0, ForestRules.SPOTS).boxed().toList());
        Collections.shuffle(free, random);
        List<MushroomSpot> grown = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            List<Mushroom> kinds = Mushroom.of(Rarity.roll(ForestRules.ODDS, random));
            Mushroom mushroom = kinds.get(random.nextInt(kinds.size()));
            free.stream()
                    .filter(spot -> ForestRules.habitatOf(spot) == mushroom.habitat())
                    .findFirst()
                    .ifPresent(spot -> {
                        free.remove(spot);
                        grown.add(new MushroomSpot(spot, mushroom));
                    });
        }
        grown.sort(Comparator.comparingInt(MushroomSpot::spot));
        return grown;
    }

    private ForestView view(long userId, LocalDate today) {
        return new ForestView(forest.standing(userId), forest.discovered(userId), weather.rainsOn(today));
    }
}
