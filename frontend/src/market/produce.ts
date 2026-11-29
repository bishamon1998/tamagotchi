import type { Messages } from "../i18n/messages";
import { cropInfo, type Garden, type ProduceId } from "../garden/garden";
import { cropImage } from "../garden/gardenArt";
import { cropName } from "../garden/bedStatus";
import { MUSHROOMS, mushroomInfo, type MushroomId } from "../forest/forest";
import { mushroomImage } from "../forest/forestArt";

export function isMushroom(produce: ProduceId): produce is MushroomId {
  return (MUSHROOMS as readonly string[]).includes(produce);
}

/** What is in the basket, in catalogue order: flowers, vegetables, then mushrooms. */
export function basketItems(garden: Pick<Garden, "crops" | "mushrooms" | "basket">): ProduceId[] {
  const all: ProduceId[] = [...garden.crops.map(({ id }) => id), ...garden.mushrooms.map(({ id }) => id)];
  return all.filter((id) => (garden.basket[id] ?? 0) > 0);
}

export function produceName(text: Messages, produce: ProduceId): string {
  return isMushroom(produce) ? text.forest.mushrooms[produce] : cropName(text.garden, produce);
}

export function produceImage(produce: ProduceId): string {
  return isMushroom(produce) ? mushroomImage(produce) : cropImage(produce);
}

/** What the market pays for one. */
export function producePrice(garden: Pick<Garden, "crops" | "mushrooms">, produce: ProduceId): number {
  return isMushroom(produce) ? mushroomInfo(garden.mushrooms, produce).price : cropInfo(garden, produce).price;
}
