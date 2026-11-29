import background from "../assets/garden/garden.png";
import seed from "../assets/garden/stage-seed.png";
import sprout from "../assets/garden/stage-sprout.png";
import bud from "../assets/garden/stage-bud.png";
import wilting from "../assets/garden/stage-wilting.png";
import { isFlower, type CropId, type FlowerId, type Growing } from "./garden";

export const gardenBackground = background;

const flowerArt = import.meta.glob<string>("../assets/garden/flowers/*.png", { eager: true, query: "?url", import: "default" });
const vegetableArt = import.meta.glob<string>("../assets/garden/vegetables/*.png", { eager: true, query: "?url", import: "default" });

/** The bloom picture of a flower: one 26x36 image per flower, named by its id. */
export function flowerImage(flower: FlowerId): string {
  return flowerArt[`../assets/garden/flowers/${flower}.png`];
}

/** A grown crop: the flower in bloom or the ripe vegetable plant, both 26x36. */
export function cropImage(crop: CropId): string {
  return isFlower(crop) ? flowerImage(crop) : vegetableArt[`../assets/garden/vegetables/${crop}.png`];
}

/** What a plant looks like now: its stage, drooping when it wilts, or its grown crop once it blooms or ripens. */
export function plantImage(plant: Growing): string {
  if (plant.stage === "bloom" && plant.crop) return cropImage(plant.crop);
  if (plant.wilting) return wilting;
  return { seed, sprout, bud, bloom: bud }[plant.stage];
}
