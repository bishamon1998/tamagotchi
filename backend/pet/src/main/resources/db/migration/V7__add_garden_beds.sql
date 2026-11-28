-- How many beds the user has: three come free, more are bought with coins. Gardens that already grow something in a
-- higher bed keep enough beds for it, so nobody loses a plant.
ALTER TABLE gardens ADD COLUMN beds INTEGER NOT NULL DEFAULT 3 CHECK (beds BETWEEN 3 AND 6);

UPDATE gardens
SET beds = GREATEST(3, (SELECT MAX(bed) + 1 FROM garden_plants WHERE garden_plants.user_id = gardens.user_id));
