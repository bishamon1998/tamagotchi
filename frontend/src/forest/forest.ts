import type { Rarity } from "../garden/garden";

/** Every mushroom that can come up in the forest, in the order of the book. Mirrors the backend's Mushroom enum. */
export const MUSHROOMS = [
  "shaggy_inkcap",
  "puffball",
  "earthstar",
  "amethyst_deceiver",
  "orange_peel_fungus",
  "slippery_jack",
  "parasol",
  "birds_nest_fungus",
  "scarlet_elf_cup",
  "greencracked_brittlegill",
  "saffron_milk_cap",
  "chanterelle",
  "bay_bolete",
  "turkey_tail",
  "birch_polypore",
  "oyster",
  "velvet_shank",
  "witches_butter",
  "enoki",
  "artist_conk",
  "fly_agaric",
  "black_saddle",
  "coral_fungus",
  "yellowfoot",
  "scarlet_waxcap",
  "amethyst_coral",
  "parrot_waxcap",
  "black_trumpet",
  "violet_webcap",
  "indigo_milk_cap",
  "cauliflower_fungus",
  "morel",
  "green_elf_cup",
  "beefsteak_fungus",
  "shiitake",
  "lions_mane",
  "chicken_of_the_woods",
  "maitake",
  "porcini",
  "caesars_mushroom",
  "matsutake",
] as const;

/** Every wild berry of the undergrowth, in the order of the book. Mirrors the backend's Berry enum. */
export const BERRIES = [
  "bearberry",
  "black_crowberry",
  "bilberry",
  "lingonberry",
  "cranberry",
  "wild_strawberry",
  "bunchberry",
  "salal",
  "stone_bramble",
  "cloudberry",
] as const;

/** Every wild plant of the undergrowth, in the order of the book. Mirrors the backend's ForestPlant enum. */
export const FOREST_PLANTS = [
  "fern",
  "horsetail",
  "wood_sorrel",
  "sweet_woodruff",
  "ramsons",
  "starflower",
  "heather",
  "wood_avens",
  "foamflower",
  "solomons_seal",
  "false_solomons_seal",
  "hepatica",
  "marsh_marigold",
  "twinflower",
  "labrador_tea",
  "bog_rosemary",
  "mayapple",
  "trillium",
  "blue_cohosh",
  "herb_paris",
  "twinleaf",
  "sundew",
] as const;

export type MushroomId = (typeof MUSHROOMS)[number];
export type BerryId = (typeof BERRIES)[number];
export type ForestPlantId = (typeof FOREST_PLANTS)[number];
/** Anything that comes up in the forest and goes in its book. */
export type FindId = MushroomId | BerryId | ForestPlantId;
export type FindKind = "mushroom" | "berry" | "plant";

/**
 * One find in the catalogue: its kind, what the market pays (0 when it does not buy it: plants and poisonous
 * mushrooms) and whether it is poisonous.
 */
export type FindInfo = { id: FindId; kind: FindKind; rarity: Rarity; price: number; poisonous: boolean };

/** A find standing on one of the forest's spots today. */
export type Standing = { spot: number; find: FindId };

/** The forest as the backend sends it (GET /api/v1/forest and after every pick). */
export type Forest = {
  /** How many places the forest has. */
  spots: number;
  /** A rainy day brings more finds. */
  raining: boolean;
  finds: Standing[];
  catalogue: FindInfo[];
  discovered: FindId[];
};

const ALL_FINDS: readonly string[] = [...MUSHROOMS, ...BERRIES, ...FOREST_PLANTS];

export function isFind(id: string): id is FindId {
  return ALL_FINDS.includes(id);
}

export function findInfo(catalogue: FindInfo[], find: FindId): FindInfo {
  return catalogue.find(({ id }) => id === find)!;
}
