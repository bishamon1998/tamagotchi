import type { Rarity } from "../garden/garden";

/** Every mushroom that can come up in the forest, in the order of the book. Mirrors the backend's Mushroom enum. */
export const MUSHROOMS = [
  "shaggy_inkcap",
  "turkey_tail",
  "oyster",
  "enoki",
  "chanterelle",
  "fly_agaric",
  "coral_fungus",
  "lions_mane",
  "morel",
  "porcini",
] as const;

export type MushroomId = (typeof MUSHROOMS)[number];

/** One mushroom in the catalogue: what the market pays, and whether it is poisonous (never bought, book only). */
export type MushroomInfo = { id: MushroomId; rarity: Rarity; price: number; poisonous: boolean };

/** A mushroom standing on one of the clearing's spots today. */
export type Standing = { spot: number; mushroom: MushroomId };

/** The forest as the backend sends it (GET /api/v1/forest and after every pick). */
export type Forest = {
  /** How many places the clearing has. */
  spots: number;
  /** A rainy day brings more mushrooms. */
  raining: boolean;
  mushrooms: Standing[];
  catalogue: MushroomInfo[];
  discovered: MushroomId[];
};

export function mushroomInfo(catalogue: MushroomInfo[], mushroom: MushroomId): MushroomInfo {
  return catalogue.find(({ id }) => id === mushroom)!;
}
