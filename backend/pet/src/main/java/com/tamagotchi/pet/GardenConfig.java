package com.tamagotchi.pet;

import java.util.random.RandomGenerator;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Randomness for the garden (which flower a seed grows into; a bean, so it can be swapped where needed) and the weather
 * settings.
 */
@Configuration
@EnableConfigurationProperties(WeatherProperties.class)
class GardenConfig {

    @Bean
    RandomGenerator gardenRandom() {
        return RandomGenerator.getDefault();
    }
}
