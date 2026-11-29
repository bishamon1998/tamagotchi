-- Beds and the basket now hold vegetables as well as flowers, so the column says crop. A vegetable is planted by name,
-- not from a seed packet, so its plant has no seed.
ALTER TABLE garden_plants RENAME COLUMN flower TO crop;
ALTER TABLE garden_plants ALTER COLUMN seed DROP NOT NULL;
ALTER TABLE flower_basket RENAME COLUMN flower TO crop;
ALTER TABLE flower_basket RENAME TO garden_basket;
