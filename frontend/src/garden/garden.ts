import type { MushroomId, MushroomInfo } from "../forest/forest";

/** Garden data as the backend sends it (GET /api/v1/garden and every garden action). */
export type SeedKind = "common" | "rare";
export type Stage = "seed" | "sprout" | "bud" | "bloom";
export type Rarity = "common" | "uncommon" | "rare";

/** Every flower that can grow, in the order of the collection book. Mirrors the backend's Flower enum. */
export const FLOWERS = [
  { id: "daisy", rarity: "common" },
  { id: "poppy", rarity: "common" },
  { id: "tulip", rarity: "common" },
  { id: "cornflower", rarity: "common" },
  { id: "bluebell", rarity: "common" },
  { id: "sunflower", rarity: "common" },
  { id: "rose", rarity: "uncommon" },
  { id: "iris", rarity: "uncommon" },
  { id: "lavender", rarity: "uncommon" },
  { id: "lily", rarity: "uncommon" },
  { id: "peony", rarity: "uncommon" },
  { id: "lotus", rarity: "rare" },
  { id: "edelweiss", rarity: "rare" },
] as const satisfies readonly { id: string; rarity: Rarity }[];

/** Every vegetable, from the quickest to the slowest. Mirrors the backend's Vegetable enum. */
export const VEGETABLES = ["peas", "carrot", "cabbage", "tomato", "eggplant", "corn", "pumpkin"] as const;

export type FlowerId = (typeof FLOWERS)[number]["id"];
export type VegetableId = (typeof VEGETABLES)[number];
/** Anything that grows in a bed. */
export type CropId = FlowerId | VegetableId;
/** Anything the basket holds and the market buys: crops from the garden and mushrooms from the forest. */
export type ProduceId = CropId | MushroomId;

/**
 * One crop in the catalogue: days of watering until it blooms or is ripe, what the market pays, what planting a
 * vegetable costs (null for flowers, which come from seed packets) and a flower's rarity (null for vegetables).
 */
export type CropInfo = {
  id: CropId;
  kind: "flower" | "vegetable";
  growDays: number;
  price: number;
  seedPrice: number | null;
  rarity: Rarity | null;
};

/**
 * A plant in a bed. `crop` is null for a flower until it blooms, so nobody knows what grows; a vegetable is named from
 * the start. `waterings` is how many days it has been watered.
 */
export type Growing = { stage: Stage; wilting: boolean; wateredToday: boolean; crop: CropId | null; waterings: number };

export type Bed = { bed: number; plant: Growing | null };

export type Garden = {
  coins: number;
  /** The market trades only by day: false while the corgi sleeps. */
  marketOpen: boolean;
  seeds: Record<SeedKind, number>;
  /** True in the answer to the day's first visit, which brought the free seed. */
  freeSeed: boolean;
  prices: Record<SeedKind, number>;
  crops: CropInfo[];
  /** The forest's catalogue, so the market can price the mushrooms in the basket. */
  mushrooms: MushroomInfo[];
  /** Only the beds the user has; the garden has room for `maxBeds`. */
  beds: Bed[];
  /** What the next bed costs, or null when every bed is bought. */
  bedPrice: number | null;
  maxBeds: number;
  /** Picked crops and mushrooms waiting to be sold (or, for flowers, put in the vase), and how many of each. */
  basket: Partial<Record<ProduceId, number>>;
  /** The flower in the vase at home, if any. */
  vase: FlowerId | null;
  discovered: FlowerId[];
};

export function rarityOf(flower: FlowerId): Rarity {
  return FLOWERS.find(({ id }) => id === flower)!.rarity;
}

export function isFlower(produce: ProduceId): produce is FlowerId {
  return FLOWERS.some(({ id }) => id === produce);
}

/** The crop's catalogue entry from the garden the backend sent. */
export function cropInfo(garden: Pick<Garden, "crops">, crop: CropId): CropInfo {
  return garden.crops.find(({ id }) => id === crop)!;
}
