package com.tamagotchi.pet;

import java.time.LocalDate;
import java.util.SplittableRandom;

import org.springframework.stereotype.Component;

/**
 * Whether it rains on a game day. The same for everyone and worked out from the day itself, so nothing is stored and
 * every visit that day agrees.
 */
@Component
class Weather {

    /** Mixes the day number into a seed, so neighbouring days do not get similar weather. */
    private static final long DAY_SEED_MIX = 0x9E3779B97F4A7C15L;

    private final WeatherProperties properties;

    Weather(WeatherProperties properties) {
        this.properties = properties;
    }

    boolean rainsOn(LocalDate day) {
        return new SplittableRandom(day.toEpochDay() * DAY_SEED_MIX).nextInt(100) < properties.rainChance();
    }
}
