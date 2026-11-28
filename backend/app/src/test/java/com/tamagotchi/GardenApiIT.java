package com.tamagotchi;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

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
 * The garden through the Mini App API, backed by a real PostgreSQL: the free daily seed, buying and planting seeds,
 * daily watering, wilting and dying, blooming into the collection, vegetable seeds bought at the market and planted by name, picking crops into the
 * basket, selling them at the market at each crop's price and putting a flower in the vase, and buying beds beyond the three free ones. Days pass by moving the
 * stored days back. Each test uses its own user.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestDatabase.class)
class GardenApiIT {

    private static final String BOT_TOKEN = "789:garden-test";
    private static final FakeBotApi telegram = createTelegram();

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
    void theFirstVisitOfTheDayGivesOneFreeSeed() throws IOException {
        JsonNode first = garden(6001);
        JsonNode second = garden(6001);

        assertThat(first.path("freeSeed").asBoolean()).isTrue();
        assertThat(first.path("seeds").path("common").asInt()).isEqualTo(1);
        assertThat(second.path("freeSeed").asBoolean()).isFalse();
        assertThat(second.path("seeds").path("common").asInt()).isEqualTo(1);
    }

    @Test
    void seedsCostCoins() throws IOException {
        setCoins(6002, 50);

        JsonNode garden = call(6002, HttpMethod.POST, "/api/v1/garden/seeds/rare/purchase");

        assertThat(garden.path("coins").asInt()).isEqualTo(10);
        assertThat(garden.path("seeds").path("rare").asInt()).isEqualTo(1);
        assertThat(status(6002, HttpMethod.POST, "/api/v1/garden/seeds/rare/purchase")).isEqualTo(409);
    }

    @Test
    void plantingUsesASeedAndKeepsTheFlowerSecret() throws IOException {
        garden(6003);

        JsonNode garden = call(6003, HttpMethod.POST, "/api/v1/garden/beds/0/plant/common");

        JsonNode plant = garden.path("beds").get(0).path("plant");
        assertThat(plant.path("stage").asText()).isEqualTo("seed");
        assertThat(plant.path("crop").isNull()).isTrue();
        assertThat(garden.path("seeds").path("common").asInt()).isZero();
        assertThat(status(6003, HttpMethod.POST, "/api/v1/garden/beds/1/plant/common")).isEqualTo(409);
    }

    @Test
    void aBedHoldsOnePlant() throws IOException {
        setCoins(6004, 50);
        call(6004, HttpMethod.POST, "/api/v1/garden/seeds/common/purchase");
        call(6004, HttpMethod.POST, "/api/v1/garden/beds/2/plant/common");

        assertThat(status(6004, HttpMethod.POST, "/api/v1/garden/beds/2/plant/common")).isEqualTo(409);
    }

    @Test
    void aCarrotGrowsOneStagePerWateredDayAndRipensOnItsThirdDay() throws IOException {
        setCoins(6005, 50);
        call(6005, HttpMethod.POST, "/api/v1/garden/seeds/carrot/purchase");
        call(6005, HttpMethod.POST, "/api/v1/garden/beds/0/plant/carrot");

        JsonNode sprout = call(6005, HttpMethod.POST, "/api/v1/garden/beds/0/water");
        int secondWateringToday = status(6005, HttpMethod.POST, "/api/v1/garden/beds/0/water");
        passDays(6005, 1);
        JsonNode bud = call(6005, HttpMethod.POST, "/api/v1/garden/beds/0/water");
        passDays(6005, 1);
        JsonNode ripe = call(6005, HttpMethod.POST, "/api/v1/garden/beds/0/water");

        assertThat(plant(sprout, 0).path("stage").asText()).isEqualTo("sprout");
        assertThat(plant(sprout, 0).path("wateredToday").asBoolean()).isTrue();
        assertThat(plant(sprout, 0).path("waterings").asInt()).isEqualTo(1);
        assertThat(secondWateringToday).isEqualTo(409);
        assertThat(plant(bud, 0).path("stage").asText()).isEqualTo("bud");
        assertThat(plant(ripe, 0).path("stage").asText()).isEqualTo("bloom");
        assertThat(ripe.path("discovered")).isEmpty();
        assertThat(status(6005, HttpMethod.POST, "/api/v1/garden/beds/0/water")).isEqualTo(409);
    }

    @Test
    void aFlowerStaysASecretUntilItBloomsIntoTheCollection() throws IOException {
        garden(6016);
        JsonNode planted = call(6016, HttpMethod.POST, "/api/v1/garden/beds/0/plant/common");
        JsonNode watered = call(6016, HttpMethod.POST, "/api/v1/garden/beds/0/water");

        String flower = growAFlower(6016, 0, false);

        assertThat(plant(planted, 0).path("crop").isNull()).isTrue();
        assertThat(plant(watered, 0).path("crop").isNull()).isTrue();
        assertThat(cropInfo(garden(6016), flower).path("kind").asText()).isEqualTo("flower");
        assertThat(ids(garden(6016).path("discovered"))).containsExactly(flower);
    }

    @Test
    void aVegetableSeedIsBoughtAtTheMarketAndKnownFromTheStart() throws IOException {
        setCoins(6017, 10);

        int pumpkinTooDear = status(6017, HttpMethod.POST, "/api/v1/garden/seeds/pumpkin/purchase");
        JsonNode bought = call(6017, HttpMethod.POST, "/api/v1/garden/seeds/carrot/purchase");
        int peasWithoutSeed = status(6017, HttpMethod.POST, "/api/v1/garden/beds/1/plant/peas");
        JsonNode planted = call(6017, HttpMethod.POST, "/api/v1/garden/beds/1/plant/carrot");

        assertThat(pumpkinTooDear).isEqualTo(409);
        assertThat(bought.path("coins").asInt()).isEqualTo(4);
        assertThat(bought.path("vegetableSeeds").path("carrot").asInt()).isEqualTo(1);
        assertThat(peasWithoutSeed).isEqualTo(409);
        assertThat(plant(planted, 1).path("crop").asText()).isEqualTo("carrot");
        assertThat(planted.path("vegetableSeeds").has("carrot")).isFalse();
        assertThat(planted.path("seeds").path("common").asInt()).isEqualTo(1);
    }

    @Test
    void everyCropHasItsOwnGrowthTimeAndPrice() throws IOException {
        JsonNode crops = garden(6018).path("crops");

        JsonNode peas = cropInfo(garden(6018), "peas");
        JsonNode pumpkin = cropInfo(garden(6018), "pumpkin");
        JsonNode daisy = cropInfo(garden(6018), "daisy");
        assertThat(crops.size()).isGreaterThan(15);
        assertThat(peas.path("growDays").asInt()).isLessThan(pumpkin.path("growDays").asInt());
        assertThat(peas.path("price").asInt()).isLessThan(pumpkin.path("price").asInt());
        assertThat(pumpkin.path("seedPrice").asInt()).isPositive();
        assertThat(daisy.path("seedPrice").isNull()).isTrue();
        assertThat(daisy.path("rarity").asText()).isEqualTo("common");
    }

    @Test
    void aMissedDayWiltsThePlantAndASecondKillsIt() throws IOException {
        garden(6006);
        call(6006, HttpMethod.POST, "/api/v1/garden/beds/2/plant/common");

        passDays(6006, 2);
        JsonNode wilting = garden(6006);
        passDays(6006, 1);
        JsonNode gone = garden(6006);

        assertThat(plant(wilting, 2).path("wilting").asBoolean()).isTrue();
        assertThat(plant(gone, 2).isNull()).isTrue();
    }

    @Test
    void wateringSavesAWiltingPlant() throws IOException {
        garden(6007);
        call(6007, HttpMethod.POST, "/api/v1/garden/beds/1/plant/common");
        passDays(6007, 2);

        JsonNode garden = call(6007, HttpMethod.POST, "/api/v1/garden/beds/1/water");

        assertThat(plant(garden, 1).path("wilting").asBoolean()).isFalse();
        assertThat(plant(garden, 1).path("stage").asText()).isEqualTo("sprout");
    }

    @Test
    void pickingABloomPutsItInTheBasketAndFreesTheBed() throws IOException {
        String flower = growAFlower(6008, 1, true);
        int coins = garden(6008).path("coins").asInt();

        JsonNode picked = call(6008, HttpMethod.POST, "/api/v1/garden/beds/1/pick");

        assertThat(picked.path("basket").path(flower).asInt()).isEqualTo(1);
        assertThat(picked.path("coins").asInt()).isEqualTo(coins);
        assertThat(plant(picked, 1).isNull()).isTrue();
        assertThat(picked.path("discovered")).hasSize(1);
    }

    @Test
    void theMarketBuysPickedFlowersByRarity() throws IOException {
        String flower = growAFlower(6011, 0, true);
        int coins = call(6011, HttpMethod.POST, "/api/v1/garden/beds/0/pick").path("coins").asInt();

        JsonNode sold = call(6011, HttpMethod.POST, "/api/v1/garden/basket/" + flower + "/sale");

        assertThat(sold.path("coins").asInt() - coins).isEqualTo(cropInfo(sold, flower).path("price").asInt());
        assertThat(sold.path("basket").has(flower)).isFalse();
        assertThat(status(6011, HttpMethod.POST, "/api/v1/garden/basket/" + flower + "/sale")).isEqualTo(409);
    }

    @Test
    void aPickedFlowerCanGoInTheVaseAtHome() throws IOException {
        String flower = growAFlower(6012, 2, true);
        call(6012, HttpMethod.POST, "/api/v1/garden/beds/2/pick");

        JsonNode garden = call(6012, HttpMethod.PUT, "/api/v1/garden/vase/" + flower);

        assertThat(garden.path("vase").asText()).isEqualTo(flower);
        assertThat(garden.path("basket").has(flower)).isFalse();
        assertThat(status(6012, HttpMethod.PUT, "/api/v1/garden/vase/" + flower)).isEqualTo(409);
    }

    @Test
    void aRipeVegetableSellsAtItsPriceButDoesNotGoInTheVase() throws IOException {
        setCoins(6019, 4);
        call(6019, HttpMethod.POST, "/api/v1/garden/seeds/radish/purchase");
        call(6019, HttpMethod.POST, "/api/v1/garden/beds/0/plant/radish");
        call(6019, HttpMethod.POST, "/api/v1/garden/beds/0/water");
        passDays(6019, 1);
        call(6019, HttpMethod.POST, "/api/v1/garden/beds/0/water");
        JsonNode picked = call(6019, HttpMethod.POST, "/api/v1/garden/beds/0/pick");

        JsonNode sold = call(6019, HttpMethod.POST, "/api/v1/garden/basket/radish/sale");

        assertThat(picked.path("basket").path("radish").asInt()).isEqualTo(1);
        assertThat(sold.path("coins").asInt() - picked.path("coins").asInt())
                .isEqualTo(cropInfo(sold, "radish").path("price").asInt());
        assertThat(status(6019, HttpMethod.PUT, "/api/v1/garden/vase/radish")).isEqualTo(404);
    }

    @Test
    void onlyABloomCanBePicked() throws IOException {
        garden(6009);
        call(6009, HttpMethod.POST, "/api/v1/garden/beds/0/plant/common");

        assertThat(status(6009, HttpMethod.POST, "/api/v1/garden/beds/0/pick")).isEqualTo(409);
        assertThat(status(6009, HttpMethod.POST, "/api/v1/garden/beds/2/pick")).isEqualTo(409);
    }

    @Test
    void aGardenStartsWithThreeBeds() throws IOException {
        JsonNode garden = garden(6013);

        assertThat(garden.path("beds")).hasSize(3);
        assertThat(garden.path("maxBeds").asInt()).isEqualTo(6);
        assertThat(garden.path("bedPrice").asInt()).isEqualTo(100);
        assertThat(status(6013, HttpMethod.POST, "/api/v1/garden/beds/3/plant/common")).isEqualTo(409);
    }

    @Test
    void moreBedsCostCoinsEachMoreThanTheLast() throws IOException {
        setCoins(6014, 150);

        JsonNode bought = call(6014, HttpMethod.POST, "/api/v1/garden/beds/purchase");

        assertThat(bought.path("beds")).hasSize(4);
        assertThat(bought.path("coins").asInt()).isEqualTo(50);
        assertThat(bought.path("bedPrice").asInt()).isEqualTo(200);
        assertThat(status(6014, HttpMethod.POST, "/api/v1/garden/beds/purchase")).isEqualTo(409);
        JsonNode planted = call(6014, HttpMethod.POST, "/api/v1/garden/beds/3/plant/common");
        assertThat(plant(planted, 3).path("stage").asText()).isEqualTo("seed");
    }

    @Test
    void aFullGardenSellsNoMoreBeds() throws IOException {
        setCoins(6015, 1000);
        garden(6015);
        jdbc.sql("UPDATE gardens SET beds = 6 WHERE user_id = :userId").param("userId", 6015).update();

        assertThat(garden(6015).path("bedPrice").isNull()).isTrue();
        assertThat(status(6015, HttpMethod.POST, "/api/v1/garden/beds/purchase")).isEqualTo(409);
    }

    @Test
    void theMarketIsClosedWhileThePetSleeps() throws IOException {
        setCoins(6020, 50);
        call(6020, HttpMethod.GET, "/api/v1/pet");
        jdbc.sql("UPDATE pets SET asleep_until = now() + interval '1 hour' WHERE user_id = :userId")
                .param("userId", 6020).update();

        JsonNode asleep = garden(6020);
        int buying = status(6020, HttpMethod.POST, "/api/v1/garden/seeds/common/purchase");
        jdbc.sql("UPDATE pets SET asleep_until = now() - interval '1 minute' WHERE user_id = :userId")
                .param("userId", 6020).update();
        JsonNode awake = call(6020, HttpMethod.POST, "/api/v1/garden/seeds/common/purchase");

        assertThat(asleep.path("marketOpen").asBoolean()).isFalse();
        assertThat(buying).isEqualTo(409);
        assertThat(awake.path("marketOpen").asBoolean()).isTrue();
        assertThat(awake.path("seeds").path("common").asInt()).isEqualTo(2);
    }

    @Test
    void rejectsUnknownBedsAndSeeds() {
        assertThat(status(6010, HttpMethod.POST, "/api/v1/garden/beds/9/water")).isEqualTo(404);
        assertThat(status(6010, HttpMethod.POST, "/api/v1/garden/seeds/golden/purchase")).isEqualTo(404);
        assertThat(status(6010, HttpMethod.POST, "/api/v1/garden/beds/0/plant/golden")).isEqualTo(404);
        assertThat(status(6010, HttpMethod.POST, "/api/v1/garden/basket/dandelion/sale")).isEqualTo(404);
    }

    /**
     * Waters the plant in the bed once a day until it blooms, however many days its flower takes; returns the flower.
     * With {@code plant} it first plants the free seed there.
     */
    private String growAFlower(long userId, int bed, boolean plant) throws IOException {
        if (plant) {
            garden(userId);
            call(userId, HttpMethod.POST, "/api/v1/garden/beds/" + bed + "/plant/common");
        }
        JsonNode garden = garden(userId);
        while (!plant(garden, bed).path("stage").asText().equals("bloom")) {
            if (!plant(garden, bed).path("wateredToday").asBoolean()) {
                garden = call(userId, HttpMethod.POST, "/api/v1/garden/beds/" + bed + "/water");
            } else {
                passDays(userId, 1);
                garden = garden(userId);
            }
        }
        return plant(garden, bed).path("crop").asText();
    }

    private static JsonNode cropInfo(JsonNode garden, String id) {
        for (JsonNode crop : garden.path("crops")) {
            if (crop.path("id").asText().equals(id)) {
                return crop;
            }
        }
        throw new AssertionError("No crop " + id);
    }

    private JsonNode garden(long userId) throws IOException {
        return call(userId, HttpMethod.GET, "/api/v1/garden");
    }

    private static JsonNode plant(JsonNode garden, int bed) {
        return garden.path("beds").get(bed).path("plant");
    }

    private static List<String> ids(JsonNode array) {
        List<String> ids = new ArrayList<>();
        array.forEach(id -> ids.add(id.asText()));
        return ids;
    }

    /** Moves every stored garden day back, as if that many game days had passed. */
    private void passDays(long userId, int days) {
        jdbc.sql("""
                UPDATE garden_plants
                SET planted_day = planted_day - :days, last_watered_day = last_watered_day - :days
                WHERE user_id = :userId
                """).param("days", days).param("userId", userId).update();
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
        String user = "{\"id\":" + userId + ",\"first_name\":\"Gardener\",\"language_code\":\"en\"}";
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
