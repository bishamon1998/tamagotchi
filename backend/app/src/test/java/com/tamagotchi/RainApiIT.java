package com.tamagotchi;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Rain through the Mini App API, backed by a real PostgreSQL, with rain every day: it waters the beds outside but not
 * the greenhouse, and brings more mushrooms to the forest. Each test uses its own user.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestDatabase.class)
class RainApiIT {

    private static final String BOT_TOKEN = "789:rain-test";
    private static final FakeBotApi telegram = createTelegram();

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcClient jdbc;

    @DynamicPropertySource
    static void telegramProperties(DynamicPropertyRegistry registry) {
        registry.add("telegram.bot-token", () -> BOT_TOKEN);
        registry.add("telegram.api-url", telegram::url);
        registry.add("weather.rain-chance", () -> 100);
    }

    @Test
    void rainWatersTheBedsOutsideButNotTheGreenhouse() throws IOException {
        setCoins(8101, 400);
        call(8101, HttpMethod.POST, "/api/v1/garden/greenhouse/purchase");

        call(8101, HttpMethod.POST, "/api/v1/garden/beds/0/plant/common");
        JsonNode garden = call(8101, HttpMethod.POST, "/api/v1/garden/seeds/common/purchase");
        garden = call(8101, HttpMethod.POST, "/api/v1/garden/beds/6/plant/common");

        assertThat(garden.path("raining").asBoolean()).isTrue();
        assertThat(garden.path("beds").get(0).path("plant").path("wateredToday").asBoolean()).isTrue();
        assertThat(garden.path("greenhouseBeds").get(0).path("plant").path("wateredToday").asBoolean()).isFalse();
        assertThat(status(8101, HttpMethod.POST, "/api/v1/garden/beds/0/water")).isEqualTo(409);
    }

    @Test
    void rainBringsOneMoreMushroom() throws IOException {
        JsonNode forest = call(8102, HttpMethod.GET, "/api/v1/forest");

        assertThat(forest.path("raining").asBoolean()).isTrue();
        assertThat(forest.path("mushrooms").size()).isBetween(2, 4);
    }

    /** Sets the balance directly, after the daily bonus was paid, so it does not add up. */
    private void setCoins(long userId, int coins) throws IOException {
        call(userId, HttpMethod.GET, "/api/v1/wallet");
        jdbc.sql("UPDATE wallets SET coins = :coins WHERE user_id = :userId")
                .param("coins", coins).param("userId", userId)
                .update();
    }

    private JsonNode call(long userId, HttpMethod method, String path) throws IOException {
        String body = api().method(method).uri(path)
                .header("Authorization", signedIn(userId))
                .retrieve().body(String.class);
        return new ObjectMapper().readTree(body);
    }

    private int status(long userId, HttpMethod method, String path) {
        return api().method(method).uri(path)
                .header("Authorization", signedIn(userId))
                .exchange((request, response) -> response.getStatusCode().value());
    }

    private static String signedIn(long userId) {
        String user = "{\"id\":" + userId + ",\"first_name\":\"Rainy\",\"language_code\":\"en\"}";
        return "tma " + TelegramLaunchData.signed(BOT_TOKEN, user, Instant.now());
    }

    private RestClient api() {
        return RestClient.create("http://localhost:" + port);
    }

    private static FakeBotApi createTelegram() {
        try {
            return new FakeBotApi();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
