package com.tamagotchi.pet;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tamagotchi.miniapp.TelegramUser;

/** The signed-in user's forest. Every call answers with the whole forest, so the Mini App redraws it from one response. */
@RestController
class ForestController {

    /**
     * {@code spots} is how many places the clearing has; {@code mushrooms} lists what stands on them today;
     * {@code catalogue} is every mushroom there is and {@code discovered} the ones the user has found; {@code raining}
     * says it rains today.
     */
    record Forest(int spots, boolean raining, List<Standing> mushrooms, List<MushroomInfo> catalogue, List<String> discovered) {

        static Forest of(ForestView view) {
            return new Forest(ForestRules.SPOTS, view.raining(),
                    view.standing().stream().map(standing -> new Standing(standing.spot(), standing.mushroom().id())).toList(),
                    MushroomInfo.all(),
                    view.discovered().stream().map(Mushroom::id).toList());
        }
    }

    record Standing(int spot, String mushroom) {
    }

    private final ForestService forest;

    ForestController(ForestService forest) {
        this.forest = forest;
    }

    /** The day's first visit brings up the day's mushrooms. */
    @GetMapping("/api/v1/forest")
    Forest forest(TelegramUser user) {
        return Forest.of(forest.visit(user.id()));
    }

    /** Picks the mushroom on the spot into the basket, or only into the book when it is poisonous. */
    @PostMapping("/api/v1/forest/spots/{spot}/pick")
    Forest pick(TelegramUser user, @PathVariable int spot) {
        return Forest.of(forest.pick(user.id(), spot));
    }
}
