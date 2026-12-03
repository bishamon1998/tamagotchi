package com.tamagotchi;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
 * The forest through the Mini App API, backed by a real PostgreSQL: the day's mushrooms, berries and plants, picking
 * them into the basket and the book (a poisonous mushroom or a plant only into the book), selling them at the market and
 * new finds the next day. Which finds stand where is set directly in the database where a test needs particular ones.
 * Each test uses its own user.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestDatabase.class)
class ForestApiIT {

    private static final String BOT_TOKEN = "789:forest-test";
    private static final FakeBotApi telegram = createTelegram();
    /** Mushrooms that grow on trunks and the fallen log; the rest grow on the ground. */
    private static final Set<String> WOOD_MUSHROOMS = Set.of("turkey_tail", "birch_polypore", "oyster", "velvet_shank",
            "witches_butter", "enoki", "artist_conk", "green_elf_cup", "beefsteak_fungus", "shiitake", "lions_mane", "chicken_of_the_woods",
            "maitake");
    /** The first spot on wood and the first in the undergrowth: the ground spots come before them. */
    private static final int FIRST_WOOD_SPOT = 4;
    private static final int FIRST_UNDERGROWTH_SPOT = 7;

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcClient jdbc;

    @DynamicPropertySource
    static void telegramProperties(DynamicPropertyRegistry registry) {
        registry.add("telegram.bot-token", () -> BOT_TOKEN);
        registry.add("telegram.api-url", telegram::url);
        // No rain, so watering behaves the same whatever the day; rain has its own test.
        registry.add("weather.rain-chance", () -> 0);
    }

    @Test
    void theDaysFindsStayAllDay() throws IOException {
        JsonNode first = forest(7001);
        JsonNode second = forest(7001);

        List<Integer> spots = spots(first);
        assertThat(spots).hasSizeBetween(2, 4).doesNotHaveDuplicates()
                .allSatisfy(spot -> assertThat(spot).isBetween(0, first.path("spots").asInt() - 1));
        assertThat(second.path("finds")).isEqualTo(first.path("finds"));
        assertThat(first.path("catalogue").size()).isEqualTo(73);
    }

    @Test
    void findsGrowWhereTheyDoInARealForest() throws IOException {
        // Over many days every kind turns up; mushrooms stand on the ground (0-3) or on wood (4-6), berries and plants in
        // the undergrowth (7-9).
        for (int day = 0; day < 40; day++) {
            JsonNode forest = forest(7007);
            Set<String> undergrowth = new HashSet<>();
            forest.path("catalogue").forEach(find -> {
                if (!find.path("kind").asText().equals("mushroom")) {
                    undergrowth.add(find.path("id").asText());
                }
            });
            for (JsonNode standing : forest.path("finds")) {
                int spot = standing.path("spot").asInt();
                String find = standing.path("find").asText();
                int expectedFirst = undergrowth.contains(find) ? FIRST_UNDERGROWTH_SPOT
                        : WOOD_MUSHROOMS.contains(find) ? FIRST_WOOD_SPOT : 0;
                int expectedEnd = undergrowth.contains(find) ? forest.path("spots").asInt()
                        : WOOD_MUSHROOMS.contains(find) ? FIRST_UNDERGROWTH_SPOT : FIRST_WOOD_SPOT;
                assertThat(spot).as(standing.toString()).isBetween(expectedFirst, expectedEnd - 1);
            }
            jdbc.sql("UPDATE forests SET grown_day = grown_day - 1 WHERE user_id = :userId").param("userId", 7007).update();
        }
    }

    @Test
    void aPickedMushroomGoesInTheBasketAndTheBook() throws IOException {
        place(7002, "porcini");

        JsonNode picked = call(7002, HttpMethod.POST, "/api/v1/forest/spots/0/pick");
        JsonNode garden = call(7002, HttpMethod.GET, "/api/v1/garden");

        assertThat(spots(picked)).doesNotContain(0);
        assertThat(ids(picked.path("discovered"))).containsExactly("porcini");
        assertThat(garden.path("basket").path("porcini").asInt()).isEqualTo(1);
        assertThat(status(7002, HttpMethod.POST, "/api/v1/forest/spots/0/pick")).isEqualTo(409);
    }

    @Test
    void aPoisonousMushroomGoesOnlyInTheBook() throws IOException {
        place(7003, "fly_agaric");

        JsonNode picked = call(7003, HttpMethod.POST, "/api/v1/forest/spots/0/pick");
        JsonNode garden = call(7003, HttpMethod.GET, "/api/v1/garden");

        assertThat(ids(picked.path("discovered"))).containsExactly("fly_agaric");
        assertThat(garden.path("basket").has("fly_agaric")).isFalse();
        assertThat(status(7003, HttpMethod.POST, "/api/v1/garden/basket/fly_agaric/sale")).isEqualTo(404);
    }

    @Test
    void berriesGoInTheBasketAndAPlantOnlyInTheBook() throws IOException {
        place(7008, "cloudberry");
        call(7008, HttpMethod.POST, "/api/v1/forest/spots/0/pick");
        place(7008, "sundew");

        JsonNode picked = call(7008, HttpMethod.POST, "/api/v1/forest/spots/0/pick");
        JsonNode garden = call(7008, HttpMethod.GET, "/api/v1/garden");

        assertThat(ids(picked.path("discovered"))).containsExactlyInAnyOrder("cloudberry", "sundew");
        assertThat(garden.path("basket").path("cloudberry").asInt()).isEqualTo(1);
        assertThat(garden.path("basket").has("sundew")).isFalse();
    }

    @Test
    void theMarketBuysMushroomsAtTheirPrice() throws IOException {
        place(7004, "chanterelle");
        call(7004, HttpMethod.POST, "/api/v1/forest/spots/0/pick");
        int coins = call(7004, HttpMethod.GET, "/api/v1/garden").path("coins").asInt();

        JsonNode sold = call(7004, HttpMethod.POST, "/api/v1/garden/basket/chanterelle/sale");

        int price = 0;
        for (JsonNode mushroom : sold.path("finds")) {
            if (mushroom.path("id").asText().equals("chanterelle")) {
                price = mushroom.path("price").asInt();
            }
        }
        assertThat(price).isPositive();
        assertThat(sold.path("coins").asInt() - coins).isEqualTo(price);
        assertThat(sold.path("basket").has("chanterelle")).isFalse();
    }

    @Test
    void aNewDayBringsNewFinds() throws IOException {
        place(7005, "oyster");
        call(7005, HttpMethod.POST, "/api/v1/forest/spots/0/pick");
        assertThat(spots(forest(7005))).isEmpty();

        jdbc.sql("UPDATE forests SET grown_day = grown_day - 1 WHERE user_id = :userId").param("userId", 7005).update();

        assertThat(spots(forest(7005))).hasSizeBetween(2, 4);
    }

    @Test
    void rejectsSpotsTheForestDoesNotHave() {
        assertThat(status(7006, HttpMethod.POST, "/api/v1/forest/spots/99/pick")).isEqualTo(404);
    }

    /** Opens the day's forest and leaves only the given find, on spot 0. */
    private void place(long userId, String find) throws IOException {
        forest(userId);
        jdbc.sql("DELETE FROM forest_finds WHERE user_id = :userId").param("userId", userId).update();
        jdbc.sql("INSERT INTO forest_finds (user_id, spot, find) VALUES (:userId, 0, :find)")
                .param("userId", userId).param("find", find).update();
    }

    private JsonNode forest(long userId) throws IOException {
        return call(userId, HttpMethod.GET, "/api/v1/forest");
    }

    private static List<Integer> spots(JsonNode forest) {
        List<Integer> spots = new ArrayList<>();
        forest.path("finds").forEach(standing -> spots.add(standing.path("spot").asInt()));
        return spots;
    }

    private static List<String> ids(JsonNode array) {
        List<String> ids = new ArrayList<>();
        array.forEach(id -> ids.add(id.asText()));
        return ids;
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
        String user = "{\"id\":" + userId + ",\"first_name\":\"Forager\",\"language_code\":\"en\"}";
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
