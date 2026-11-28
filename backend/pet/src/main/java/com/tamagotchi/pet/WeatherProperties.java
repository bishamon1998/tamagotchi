package com.tamagotchi.pet;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Weather settings: the chance (out of 100) that it rains on a game day. */
@ConfigurationProperties("weather")
record WeatherProperties(int rainChance) {
}
