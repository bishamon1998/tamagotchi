package com.tamagotchi.pet;

import java.sql.Date;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Stores each user's forest: the mushrooms standing today and the ones they have found. */
@Repository
class ForestRepository {

    private final JdbcClient jdbc;

    ForestRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** The game day the mushrooms last came up (null before the first visit), locked until the transaction ends. */
    LocalDate lockGrownDay(long userId) {
        jdbc.sql(ForestSql.CREATE_IF_MISSING).param("userId", userId).update();
        // Wrapped, because the single row may hold no day yet and a bare null is not a result.
        return jdbc.sql(ForestSql.FIND_GROWN_DAY_FOR_UPDATE)
                .param("userId", userId)
                .query((row, rowNumber) -> Optional.ofNullable(row.getDate("grown_day")).map(Date::toLocalDate))
                .single()
                .orElse(null);
    }

    /** Replaces whatever stands in the forest with the day's new mushrooms. */
    void regrow(long userId, LocalDate day, List<MushroomSpot> mushrooms) {
        jdbc.sql(ForestSql.CLEAR).param("userId", userId).update();
        for (MushroomSpot standing : mushrooms) {
            jdbc.sql(ForestSql.GROW)
                    .param("userId", userId)
                    .param("spot", standing.spot())
                    .param("mushroom", standing.mushroom().id())
                    .update();
        }
        jdbc.sql(ForestSql.SET_GROWN_DAY).param("userId", userId).param("day", Date.valueOf(day), Types.DATE).update();
    }

    List<MushroomSpot> standing(long userId) {
        return jdbc.sql(ForestSql.FIND_STANDING)
                .param("userId", userId)
                .query((row, rowNumber) -> new MushroomSpot(row.getInt("spot"),
                        Mushroom.byId(row.getString("mushroom")).orElseThrow()))
                .list();
    }

    void pick(long userId, int spot) {
        jdbc.sql(ForestSql.PICK).param("userId", userId).param("spot", spot).update();
    }

    Set<Mushroom> discovered(long userId) {
        Set<Mushroom> mushrooms = EnumSet.noneOf(Mushroom.class);
        jdbc.sql(ForestSql.FIND_DISCOVERED)
                .param("userId", userId)
                .query((row, rowNumber) -> row.getString("mushroom"))
                .list()
                .forEach(id -> Mushroom.byId(id).ifPresent(mushrooms::add));
        return mushrooms;
    }

    void discover(long userId, Mushroom mushroom, Instant at) {
        jdbc.sql(ForestSql.DISCOVER)
                .param("userId", userId)
                .param("mushroom", mushroom.id())
                .param("discoveredAt", Timestamp.from(at))
                .update();
    }
}
