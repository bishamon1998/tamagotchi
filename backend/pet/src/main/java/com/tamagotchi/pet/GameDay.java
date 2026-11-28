package com.tamagotchi.pet;

import java.time.Instant;
import java.time.LocalDate;

/** The game day an instant falls on: days start at midnight in {@link PetRules#DAY_ZONE}. */
final class GameDay {

    static LocalDate of(Instant instant) {
        return LocalDate.ofInstant(instant, PetRules.DAY_ZONE);
    }

    private GameDay() {
    }
}
