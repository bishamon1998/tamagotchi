-- The user's forest: the game day its mushrooms last came up. A new day brings new mushrooms in place of the old.
CREATE TABLE forests (
    user_id    BIGINT PRIMARY KEY,
    grown_day  DATE
);

-- Mushrooms standing in the forest today, one per spot on the clearing; a picked one is deleted.
CREATE TABLE forest_mushrooms (
    user_id  BIGINT  NOT NULL,
    spot     INTEGER NOT NULL,
    mushroom TEXT    NOT NULL,
    PRIMARY KEY (user_id, spot)
);

-- Mushrooms the user has found at least once: the forest's book.
CREATE TABLE discovered_mushrooms (
    user_id       BIGINT      NOT NULL,
    mushroom      TEXT        NOT NULL,
    discovered_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (user_id, mushroom)
);
