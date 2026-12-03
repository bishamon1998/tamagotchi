import type { Messages } from "../i18n/messages";
import type { BookEntry } from "../components/collection/CollectionBookDialog";
import type { Reveal } from "../components/collection/RevealDialog";
import { findInfo, type FindId, type FindInfo } from "./forest";
import { findImage } from "./forestArt";

/** The forest book's pages: every mushroom, berry and plant, known once the user has found it. */
export function findEntries(text: Messages, catalogue: FindInfo[], discovered: FindId[]): BookEntry[] {
  return catalogue.map(({ id, rarity }) => ({
    id,
    image: findImage(id),
    known: discovered.includes(id),
    name: text.forest.names[id],
    rarity: text.garden.rarity[rarity],
    fact: text.forest.facts[id],
  }));
}

/** A find picked for the first time, shown up close. */
export function findReveal(text: Messages, catalogue: FindInfo[], find: FindId): Reveal {
  return {
    name: text.forest.names[find],
    image: findImage(find),
    rarity: text.garden.rarity[findInfo(catalogue, find).rarity],
    fact: text.forest.facts[find],
  };
}
