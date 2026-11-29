-- The greenhouse (bought once, with beds of its own), and garden supplies in hand: trellises not yet put on a bed and
-- bags of compost.
ALTER TABLE gardens ADD COLUMN greenhouse BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE gardens ADD COLUMN trellises INTEGER NOT NULL DEFAULT 0 CHECK (trellises >= 0);
ALTER TABLE gardens ADD COLUMN compost INTEGER NOT NULL DEFAULT 0 CHECK (compost >= 0);

-- Compost speeds a plant up once.
ALTER TABLE garden_plants ADD COLUMN composted BOOLEAN NOT NULL DEFAULT FALSE;

-- Beds with a trellis on them; a trellis stays on its bed for good.
CREATE TABLE garden_trellises (
    user_id BIGINT  NOT NULL,
    bed     INTEGER NOT NULL,
    PRIMARY KEY (user_id, bed)
);
