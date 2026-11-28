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
 * The greenhouse, trellises and compost through the Mini App API, backed by a real PostgreSQL: buying the greenhouse
 * opens its beds, heat-loving vegetables grow only there, climbing ones need a trellis on their bed, and compost speeds
 * a plant up once. No rain, so only the watering can waters. Each test uses its own user.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestDatabase.class)
class GreenhouseApiIT {

    private static final String BOT_TOKEN = "789:greenhouse-test";
    private static final FakeBotApi telegram = createTelegram();
    /** The first greenhouse bed: they are numbered after the garden's six. */
    private static final int GREENHOUSE_BED = 6;

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcClient jdbc;

    @DynamicPropertySource
    static void telegramProperties(DynamicPropertyRegistry registry) {
        registry.add("telegram.bot-token", () -> BOT_TOKEN);
        registry.add("telegram.api-url", telegram::url);
        registry.add("weather.rain-chance", () -> 0);
    }

    @Test
    void theGreenhouseOpensItsOwnBeds() throws IOException {
        setCoins(8001, 350);

        JsonNode before = garden(8001);
        int plantingBefore = status(8001, HttpMethod.POST, "/api/v1/garden/beds/" + GREENHOUSE_BED + "/plant/common");
        JsonNode bought = call(8001, HttpMethod.POST, "/api/v1/garden/greenhouse/purchase");

        assertThat(before.path("greenhouseBeds")).isEmpty();
        assertThat(before.path("greenhousePrice").asInt()).isEqualTo(300);
        assertThat(plantingBefore).isEqualTo(409);
        assertThat(bought.path("coins").asInt()).isEqualTo(50);
        assertThat(bought.path("greenhousePrice").isNull()).isTrue();
        assertThat(bought.path("greenhouseBeds")).hasSize(3);
        assertThat(bought.path("greenhouseBeds").get(0).path("bed").asInt()).isEqualTo(GREENHOUSE_BED);
        assertThat(status(8001, HttpMethod.POST, "/api/v1/garden/greenhouse/purchase")).isEqualTo(409);
        assertThat(status(8001, HttpMethod.POST, "/api/v1/garden/beds/9/plant/common")).isEqualTo(404);
    }

    @Test
    void heatLovingVegetablesGrowOnlyInTheGreenhouse() throws IOException {
        setCoins(8002, 400);
        call(8002, HttpMethod.POST, "/api/v1/garden/greenhouse/purchase");
        call(8002, HttpMethod.POST, "/api/v1/garden/seeds/eggplant/purchase");

        int outside = status(8002, HttpMethod.POST, "/api/v1/garden/beds/0/plant/eggplant");
        JsonNode inside = call(8002, HttpMethod.POST, "/api/v1/garden/beds/" + GREENHOUSE_BED + "/plant/eggplant");

        assertThat(outside).isEqualTo(409);
        assertThat(inside.path("greenhouseBeds").get(0).path("plant").path("crop").asText()).isEqualTo("eggplant");
    }

    @Test
    void climbingVegetablesNeedATrellisOnTheirBed() throws IOException {
        setCoins(8003, 100);
        call(8003, HttpMethod.POST, "/api/v1/garden/seeds/peas/purchase");

        int withoutTrellis = status(8003, HttpMethod.POST, "/api/v1/garden/beds/0/plant/peas");
        int noTrellisInHand = status(8003, HttpMethod.POST, "/api/v1/garden/beds/0/trellis");
        JsonNode bought = call(8003, HttpMethod.POST, "/api/v1/garden/supplies/trellis/purchase");
        JsonNode placed = call(8003, HttpMethod.POST, "/api/v1/garden/beds/0/trellis");
        JsonNode planted = call(8003, HttpMethod.POST, "/api/v1/garden/beds/0/plant/peas");

        assertThat(withoutTrellis).isEqualTo(409);
        assertThat(noTrellisInHand).isEqualTo(409);
        assertThat(bought.path("supplies").path("trellises").asInt()).isEqualTo(1);
        assertThat(placed.path("supplies").path("trellises").asInt()).isZero();
        assertThat(placed.path("beds").get(0).path("trellis").asBoolean()).isTrue();
        assertThat(planted.path("beds").get(0).path("plant").path("crop").asText()).isEqualTo("peas");
        assertThat(status(8003, HttpMethod.POST, "/api/v1/garden/beds/0/trellis")).isEqualTo(409);
    }

    @Test
    void compostGivesAPlantOneMoreDayOfGrowthOnce() throws IOException {
        setCoins(8004, 100);
        call(8004, HttpMethod.POST, "/api/v1/garden/seeds/radish/purchase");
        call(8004, HttpMethod.POST, "/api/v1/garden/beds/0/plant/radish");
        call(8004, HttpMethod.POST, "/api/v1/garden/supplies/compost/purchase");
        call(8004, HttpMethod.POST, "/api/v1/garden/supplies/compost/purchase");

        JsonNode watered = call(8004, HttpMethod.POST, "/api/v1/garden/beds/0/water");
        JsonNode composted = call(8004, HttpMethod.POST, "/api/v1/garden/beds/0/compost");

        assertThat(watered.path("beds").get(0).path("plant").path("waterings").asInt()).isEqualTo(1);
        // A radish needs two days, so the compost ripens it today.
        assertThat(composted.path("beds").get(0).path("plant").path("stage").asText()).isEqualTo("bloom");
        assertThat(composted.path("beds").get(0).path("plant").path("composted").asBoolean()).isTrue();
        assertThat(composted.path("supplies").path("compost").asInt()).isEqualTo(1);
        assertThat(status(8004, HttpMethod.POST, "/api/v1/garden/beds/0/compost")).isEqualTo(409);
    }

    @Test
    void suppliesAreSoldOnlyWhileTheMarketIsOpen() throws IOException {
        setCoins(8005, 100);
        call(8005, HttpMethod.GET, "/api/v1/pet");
        jdbc.sql("UPDATE pets SET asleep_until = now() + interval '1 hour' WHERE user_id = :userId")
                .param("userId", 8005).update();

        assertThat(status(8005, HttpMethod.POST, "/api/v1/garden/supplies/compost/purchase")).isEqualTo(409);
        assertThat(status(8005, HttpMethod.POST, "/api/v1/garden/supplies/shovel/purchase")).isEqualTo(404);
    }

    private JsonNode garden(long userId) throws IOException {
        return call(userId, HttpMethod.GET, "/api/v1/garden");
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
        String user = "{\"id\":" + userId + ",\"first_name\":\"Grower\",\"language_code\":\"en\"}";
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
