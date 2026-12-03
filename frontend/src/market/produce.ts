import type { Messages } from "../i18n/messages";
import { cropInfo, type Garden, type ProduceId } from "../garden/garden";
import { cropImage } from "../garden/gardenArt";
import { cropName } from "../garden/bedStatus";
import { findInfo, isFind } from "../forest/forest";
import { findImage } from "../forest/forestArt";

/** What is in the basket, in catalogue order: flowers, vegetables, then the forest's finds. */
export function basketItems(garden: Pick<Garden, "crops" | "finds" | "basket">): ProduceId[] {
  const all: ProduceId[] = [...garden.crops.map(({ id }) => id), ...garden.finds.map(({ id }) => id)];
  return all.filter((id) => (garden.basket[id] ?? 0) > 0);
}

export function produceName(text: Messages, produce: ProduceId): string {
  return isFind(produce) ? text.forest.names[produce] : cropName(text.garden, produce);
}

export function produceImage(produce: ProduceId): string {
  return isFind(produce) ? findImage(produce) : cropImage(produce);
}

/** What the market pays for one. */
export function producePrice(garden: Pick<Garden, "crops" | "finds">, produce: ProduceId): number {
  return isFind(produce) ? findInfo(garden.finds, produce).price : cropInfo(garden, produce).price;
}
