import type { Messages } from "../i18n/messages";
import type { CropInfo } from "./garden";

/** A vegetable card's terms, with what the vegetable needs (the greenhouse, a trellis) after them. */
export function vegetableTerms(text: Messages["garden"], info: CropInfo, terms: string): string {
  return [terms, ...info.needs.map((need) => text.needs[need])].join(". ");
}
