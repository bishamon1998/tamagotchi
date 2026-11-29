-- Vegetable seeds are now bought at the market and kept until planted, like flower seed packets.
CREATE TABLE vegetable_seeds (
    user_id   BIGINT  NOT NULL,
    vegetable TEXT    NOT NULL,
    count     INTEGER NOT NULL CHECK (count >= 0),
    PRIMARY KEY (user_id, vegetable)
);
