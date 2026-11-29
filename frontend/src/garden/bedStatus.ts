import type { Messages } from "../i18n/messages";
import { cropInfo, isFlower, type Bed, type CropId, type Garden } from "./garden";

type Text = Messages["garden"];

/** A crop's name in the user's language. */
export function cropName(text: Text, crop: CropId): string {
  return isFlower(crop) ? text.flowers[crop] : text.vegetables[crop];
}

/**
 * One line about a bed: empty, a bloomed flower or a ripe vegetable, wilting, or the stage; a vegetable also says how
 * many of its days of watering are done (a flower's are unknown until it blooms).
 */
export function bedStatus(text: Text, bed: Bed, garden: Pick<Garden, "crops">): string {
  const plant = bed.plant;
  if (!plant) return text.emptyBed;
  if (plant.stage === "bloom" && plant.crop) {
    return isFlower(plant.crop) ? text.bloomed(cropName(text, plant.crop)) : text.ripe(cropName(text, plant.crop));
  }
  if (plant.wilting) return text.wilting;
  if (plant.crop) {
    return text.growing(cropName(text, plant.crop), text.stages[plant.stage], plant.waterings, cropInfo(garden, plant.crop).growDays);
  }
  return text.stages[plant.stage];
}
