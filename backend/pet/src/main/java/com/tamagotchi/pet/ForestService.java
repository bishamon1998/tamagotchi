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
 * The forest: every game day a few mushrooms, berries and plants come up, in place of yesterday's. Picking one adds it
 * to the book and, when the market buys it, to the garden's basket. Rain brings more finds. Picking locks the garden
 * (for the basket) before the forest, so it cannot deadlock with the garden's own changes.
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

    /** Picks the find on the spot: 404 for a spot the forest does not have, 409 when nothing stands there. */
    @Transactional
    ForestView pick(long userId, int spot) {
        if (spot < 0 || spot >= ForestRules.SPOTS) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such spot: " + spot);
        }
        Instant now = clock.instant();
        garden.lockSeeds(userId);
        LocalDate today = GameDay.of(now);
        growToday(userId, today);
        ForestFind find = forest.standing(userId).stream()
                .filter(standing -> standing.spot() == spot)
                .map(FindSpot::find)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Nothing grows on this spot"));
        forest.pick(userId, spot);
        forest.discover(userId, find, now);
        if (find.sellable()) {
            garden.addToBasket(userId, find);
        }
        return view(userId, today);
    }

    /** Locks the forest and, on the day's first visit, brings up the day's finds. */
    private void growToday(long userId, LocalDate today) {
        if (!today.equals(forest.lockGrownDay(userId))) {
            forest.regrow(userId, today, grow(weather.rainsOn(today)));
        }
    }

    /**
     * A few finds (one more after rain), each of a rarity by the forest's odds, on a random free spot where that find
     * grows (the ground, wood or the undergrowth). The spots of each kind are few, so a find with no free spot left does
     * not come up.
     */
    private List<FindSpot> grow(boolean raining) {
        int count = ForestRules.FEWEST_FINDS
                + random.nextInt(ForestRules.MOST_FINDS - ForestRules.FEWEST_FINDS + 1)
                + (raining ? ForestRules.RAIN_EXTRA_FINDS : 0);
        List<Integer> free = new ArrayList<>(IntStream.range(0, ForestRules.SPOTS).boxed().toList());
        Collections.shuffle(free, random);
        List<FindSpot> grown = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            List<ForestFind> kinds = ForestFind.of(Rarity.roll(ForestRules.ODDS, random));
            ForestFind find = kinds.get(random.nextInt(kinds.size()));
            free.stream()
                    .filter(spot -> ForestRules.habitatOf(spot) == find.habitat())
                    .findFirst()
                    .ifPresent(spot -> {
                        free.remove(spot);
                        grown.add(new FindSpot(spot, find));
                    });
        }
        grown.sort(Comparator.comparingInt(FindSpot::spot));
        return grown;
    }

    private ForestView view(long userId, LocalDate today) {
        return new ForestView(forest.standing(userId), forest.discovered(userId), weather.rainsOn(today));
    }
}
