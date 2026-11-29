import type { Messages } from "../i18n/messages";
import type { BookEntry } from "../components/collection/CollectionBookDialog";
import type { Reveal } from "../components/collection/RevealDialog";
import { FLOWERS, rarityOf, type FlowerId } from "./garden";
import { flowerImage } from "./gardenArt";

type Text = Messages["garden"];

/** The flower book's pages: every flower, known once the user has grown it. */
export function flowerEntries(text: Text, discovered: FlowerId[]): BookEntry[] {
  return FLOWERS.map(({ id, rarity }) => ({
    id,
    image: flowerImage(id),
    known: discovered.includes(id),
    name: text.flowers[id],
    rarity: text.rarity[rarity],
    fact: text.facts[id],
  }));
}

/** A picked flower shown up close. */
export function flowerReveal(text: Text, flower: FlowerId): Reveal {
  return { name: text.flowers[flower], image: flowerImage(flower), rarity: text.rarity[rarityOf(flower)], fact: text.facts[flower] };
}
