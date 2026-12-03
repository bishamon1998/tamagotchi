-- The forest now brings up wild berries and plants besides mushrooms, so its tables hold any find.
ALTER TABLE forest_mushrooms RENAME TO forest_finds;
ALTER TABLE forest_finds RENAME COLUMN mushroom TO find;

ALTER TABLE discovered_mushrooms RENAME TO discovered_finds;
ALTER TABLE discovered_finds RENAME COLUMN mushroom TO find;
