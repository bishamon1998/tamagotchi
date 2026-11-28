import type { Messages } from "../i18n/messages";
import type { BookEntry } from "../components/collection/CollectionBookDialog";
import type { Reveal } from "../components/collection/RevealDialog";
import { mushroomInfo, type MushroomId, type MushroomInfo } from "./forest";
import { mushroomImage } from "./forestArt";

/** The mushroom book's pages: every mushroom, known once the user has found it. */
export function mushroomEntries(text: Messages, catalogue: MushroomInfo[], discovered: MushroomId[]): BookEntry[] {
  return catalogue.map(({ id, rarity }) => ({
    id,
    image: mushroomImage(id),
    known: discovered.includes(id),
    name: text.forest.mushrooms[id],
    rarity: text.garden.rarity[rarity],
    fact: text.forest.facts[id],
  }));
}

/** A mushroom found for the first time, shown up close. */
export function mushroomReveal(text: Messages, catalogue: MushroomInfo[], mushroom: MushroomId): Reveal {
  return {
    name: text.forest.mushrooms[mushroom],
    image: mushroomImage(mushroom),
    rarity: text.garden.rarity[mushroomInfo(catalogue, mushroom).rarity],
    fact: text.forest.facts[mushroom],
  };
}
