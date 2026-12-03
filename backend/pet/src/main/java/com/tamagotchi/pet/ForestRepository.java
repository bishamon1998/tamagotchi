package com.tamagotchi.pet;

import java.sql.Date;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Stores each user's forest: the finds standing today and the ones they have found. */
@Repository
class ForestRepository {

    private final JdbcClient jdbc;

    ForestRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** The game day the finds last came up (null before the first visit), locked until the transaction ends. */
    LocalDate lockGrownDay(long userId) {
        jdbc.sql(ForestSql.CREATE_IF_MISSING).param("userId", userId).update();
        // Wrapped, because the single row may hold no day yet and a bare null is not a result.
        return jdbc.sql(ForestSql.FIND_GROWN_DAY_FOR_UPDATE)
                .param("userId", userId)
                .query((row, rowNumber) -> Optional.ofNullable(row.getDate("grown_day")).map(Date::toLocalDate))
                .single()
                .orElse(null);
    }

    /** Replaces whatever stands in the forest with the day's new finds. */
    void regrow(long userId, LocalDate day, List<FindSpot> finds) {
        jdbc.sql(ForestSql.CLEAR).param("userId", userId).update();
        for (FindSpot standing : finds) {
            jdbc.sql(ForestSql.GROW)
                    .param("userId", userId)
                    .param("spot", standing.spot())
                    .param("find", standing.find().id())
                    .update();
        }
        jdbc.sql(ForestSql.SET_GROWN_DAY).param("userId", userId).param("day", Date.valueOf(day), Types.DATE).update();
    }

    List<FindSpot> standing(long userId) {
        return jdbc.sql(ForestSql.FIND_STANDING)
                .param("userId", userId)
                .query((row, rowNumber) -> new FindSpot(row.getInt("spot"),
                        ForestFind.byId(row.getString("find")).orElseThrow()))
                .list();
    }

    void pick(long userId, int spot) {
        jdbc.sql(ForestSql.PICK).param("userId", userId).param("spot", spot).update();
    }

    Set<ForestFind> discovered(long userId) {
        Set<ForestFind> finds = new LinkedHashSet<>();
        jdbc.sql(ForestSql.FIND_DISCOVERED)
                .param("userId", userId)
                .query((row, rowNumber) -> row.getString("find"))
                .list()
                .forEach(id -> ForestFind.byId(id).ifPresent(finds::add));
        return finds;
    }

    void discover(long userId, ForestFind find, Instant at) {
        jdbc.sql(ForestSql.DISCOVER)
                .param("userId", userId)
                .param("find", find.id())
                .param("discoveredAt", Timestamp.from(at))
                .update();
    }
}
