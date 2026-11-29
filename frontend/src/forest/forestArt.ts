import type { MushroomId } from "./forest";

const mushroomArt = import.meta.glob<string>("../assets/forest/mushrooms/*.png", { eager: true, query: "?url", import: "default" });

/** A mushroom's picture: one 26x36 image per mushroom, named by its id. */
export function mushroomImage(mushroom: MushroomId): string {
  return mushroomArt[`../assets/forest/mushrooms/${mushroom}.png`];
}
