import type { FindId, FindInfo } from "../forest/forest";

/** Garden data as the backend sends it (GET /api/v1/garden and every garden action). */
export type SeedKind = "common" | "rare";
export type Stage = "seed" | "sprout" | "bud" | "bloom";
export type Rarity = "common" | "uncommon" | "rare";

/** Every flower that can grow, in the order of the collection book. Mirrors the backend's Flower enum. */
export const FLOWERS = [
  { id: "daisy", rarity: "common" },
  { id: "poppy", rarity: "common" },
  { id: "snowdrop", rarity: "common" },
  { id: "crocus", rarity: "common" },
  { id: "pansy", rarity: "common" },
  { id: "forget_me_not", rarity: "common" },
  { id: "nigella", rarity: "common" },
  { id: "godetia", rarity: "common" },
  { id: "grape_hyacinth", rarity: "common" },
  { id: "tulip", rarity: "common" },
  { id: "cornflower", rarity: "common" },
  { id: "bluebell", rarity: "common" },
  { id: "daffodil", rarity: "common" },
  { id: "marigold", rarity: "common" },
  { id: "zinnia", rarity: "common" },
  { id: "carnation", rarity: "common" },
  { id: "cosmos", rarity: "common" },
  { id: "snapdragon", rarity: "common" },
  { id: "african_daisy", rarity: "common" },
  { id: "gazania", rarity: "common" },
  { id: "globe_amaranth", rarity: "common" },
  { id: "verbena", rarity: "common" },
  { id: "wallflower", rarity: "common" },
  { id: "scabiosa", rarity: "common" },
  { id: "strawflower", rarity: "common" },
  { id: "cockscomb", rarity: "common" },
  { id: "stock_flower", rarity: "common" },
  { id: "sweet_pea", rarity: "common" },
  { id: "heliotrope", rarity: "common" },
  { id: "sunflower", rarity: "common" },
  { id: "freesia", rarity: "common" },
  { id: "gerbera", rarity: "common" },
  { id: "rose", rarity: "uncommon" },
  { id: "iris", rarity: "uncommon" },
  { id: "lavender", rarity: "uncommon" },
  { id: "anemone", rarity: "uncommon" },
  { id: "foxglove", rarity: "uncommon" },
  { id: "lily_of_the_valley", rarity: "uncommon" },
  { id: "hollyhock", rarity: "uncommon" },
  { id: "balloon_flower", rarity: "uncommon" },
  { id: "bee_balm", rarity: "uncommon" },
  { id: "alstroemeria", rarity: "uncommon" },
  { id: "ixia", rarity: "uncommon" },
  { id: "columbine", rarity: "uncommon" },
  { id: "cyclamen", rarity: "uncommon" },
  { id: "ranunculus", rarity: "uncommon" },
  { id: "lily", rarity: "uncommon" },
  { id: "peony", rarity: "uncommon" },
  { id: "bleeding_heart", rarity: "uncommon" },
  { id: "chrysanthemum", rarity: "uncommon" },
  { id: "dahlia", rarity: "uncommon" },
  { id: "fuchsia", rarity: "uncommon" },
  { id: "hydrangea", rarity: "uncommon" },
  { id: "love_lies_bleeding", rarity: "uncommon" },
  { id: "delphinium", rarity: "uncommon" },
  { id: "nerine", rarity: "uncommon" },
  { id: "clematis", rarity: "uncommon" },
  { id: "lisianthus", rarity: "uncommon" },
  { id: "jasmine", rarity: "uncommon" },
  { id: "tuberose", rarity: "uncommon" },
  { id: "lotus", rarity: "rare" },
  { id: "camellia", rarity: "rare" },
  { id: "hibiscus", rarity: "rare" },
  { id: "edelweiss", rarity: "rare" },
  { id: "orchid", rarity: "rare" },
] as const satisfies readonly { id: string; rarity: Rarity }[];

/** Every vegetable, from the quickest to the slowest. Mirrors the backend's Vegetable enum. */
export const VEGETABLES = [
  "radish",
  "peas",
  "chard",
  "bok_choy",
  "potato",
  "onion",
  "turnip",
  "carrot",
  "beet",
  "kohlrabi",
  "garlic",
  "parsnip",
  "rutabaga",
  "cabbage",
  "leek",
  "celery",
  "zucchini",
  "acorn_squash",
  "broccoli",
  "tomato",
  "fennel",
  "eggplant",
  "bell_pepper",
  "chili",
  "okra",
  "sweet_potato",
  "cauliflower",
  "corn",
  "romanesco",
  "asparagus",
  "artichoke",
  "pumpkin",
] as const;

export type FlowerId = (typeof FLOWERS)[number]["id"];
export type VegetableId = (typeof VEGETABLES)[number];
/** Anything that grows in a bed. */
export type CropId = FlowerId | VegetableId;
/** Anything the basket holds and the market buys: crops from the garden and mushrooms and berries from the forest. */
export type ProduceId = CropId | FindId;

/**
 * One crop in the catalogue: days of watering until it blooms or is ripe, what the market pays, what planting a
 * vegetable costs (null for flowers, which come from seed packets), a flower's rarity (null for vegetables) and what a
 * vegetable needs besides a seed.
 */
export type CropInfo = {
  id: CropId;
  kind: "flower" | "vegetable";
  growDays: number;
  price: number;
  seedPrice: number | null;
  rarity: Rarity | null;
  needs: GrowingNeed[];
};

/** Heat-loving vegetables grow only in the greenhouse; climbing ones need a trellis on their bed. */
export type GrowingNeed = "greenhouse" | "trellis";

/** Trellises and bags of compost in hand, and what one more of each costs at the market. */
export type Supplies = { trellises: number; compost: number; trellisPrice: number; compostPrice: number };

/**
 * A plant in a bed. `crop` is null for a flower until it blooms, so nobody knows what grows; a vegetable is named from
 * the start. `waterings` is how many days of growth it has had (watering or compost); `composted` says it has had its
 * compost, which it gets once.
 */
export type Growing = { stage: Stage; wilting: boolean; wateredToday: boolean; crop: CropId | null; waterings: number; composted: boolean };

/** A bed in the garden or the greenhouse; `trellis` says a trellis stands on it. */
export type Bed = { bed: number; plant: Growing | null; trellis: boolean };

export type Garden = {
  coins: number;
  /** The market trades only by day: false while the corgi sleeps. */
  marketOpen: boolean;
  /** Rain waters the beds outside today, but not the greenhouse. */
  raining: boolean;
  supplies: Supplies;
  /** What the greenhouse costs, or null once it is bought. */
  greenhousePrice: number | null;
  /** The greenhouse's beds once it is bought, numbered after the garden's. */
  greenhouseBeds: Bed[];
  seeds: Record<SeedKind, number>;
  /** Vegetable seeds bought at the market and not planted yet, and how many of each. */
  vegetableSeeds: Partial<Record<VegetableId, number>>;
  /** True in the answer to the day's first visit, which brought the free seed. */
  freeSeed: boolean;
  prices: Record<SeedKind, number>;
  crops: CropInfo[];
  /** The forest's catalogue, so the market can price the mushrooms and berries in the basket. */
  finds: FindInfo[];
  /** Only the beds the user has; the garden has room for `maxBeds`. */
  beds: Bed[];
  /** What the next bed costs, or null when every bed is bought. */
  bedPrice: number | null;
  maxBeds: number;
  /** Picked crops, mushrooms and berries waiting to be sold (or, for flowers, put in the vase), and how many of each. */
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
