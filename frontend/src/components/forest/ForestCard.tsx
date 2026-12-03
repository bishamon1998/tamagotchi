import "./ForestCard.css";
import { useState } from "react";
import type { Messages } from "../../i18n/messages";
import { findInfo, type FindId, type Standing } from "../../forest/forest";
import { findImage } from "../../forest/forestArt";
import { findEntries, findReveal } from "../../forest/findBook";
import { useForest } from "../../forest/useForest";
import { moodOf, type PetState } from "../../pet/petNeeds";
import type { PetDemo } from "../../pet/petDemo";
import { PixelStage } from "../PixelStage";
import { PlacePet } from "../places/PlacePet";
import { CollectionBookDialog } from "../collection/CollectionBookDialog";
import { RevealDialog } from "../collection/RevealDialog";
import { ForestScene } from "./ForestScene";

/** `demo` is a tester asking to see an animation on the corgi here (see TesterPanel). */
type Props = { initData: string; pet: PetState; text: Messages; demo?: PetDemo | null };

/** The book button's picture: the rarest mushroom. */
const BOOK_ICON: FindId = "porcini";

/**
 * The forest, where the corgi comes along: every day a few mushrooms, berries and plants come up. A picked one goes in
 * the basket for the market (a poisonous mushroom or a plant only in the book); one found for the first time is shown
 * up close.
 */
export function ForestCard({ initData, pet, text, demo = null }: Props) {
  const { forest, pending, failed, pick } = useForest(initData);
  const [found, setFound] = useState<FindId | null>(null);
  const [revealed, setRevealed] = useState<FindId | null>(null);
  const [bookOpen, setBookOpen] = useState(false);
  const words = text.forest;

  if (!forest) {
    return (
      <section className="forest-card">
        <p className="forest-card__note" role={failed ? "alert" : "status"}>{failed ? words.failed : text.loading}</p>
      </section>
    );
  }

  const info = (find: FindId) => findInfo(forest.catalogue, find);

  /** Where a picked find went: the basket, or the book alone for a poisonous mushroom or a plant. */
  function wentWhere(find: FindId): string {
    const { kind, poisonous } = info(find);
    const say = poisonous ? words.poisonous : kind === "plant" ? words.toBookOnly : words.found;
    return say(words.names[find]);
  }

  /** Where the last pick went, then what to do next: tap a find, or come back tomorrow. */
  function note(): string {
    const lines: string[] = [];
    if (found) lines.push(wentWhere(found));
    if (forest!.finds.length === 0) lines.push(words.empty);
    else if (!found) lines.push(words.hint);
    return lines.join(" ");
  }

  async function pickStanding({ spot, find }: Standing) {
    const firstFind = !forest!.discovered.includes(find);
    if (!(await pick(spot))) return;
    setFound(find);
    if (firstFind) setRevealed(find);
  }

  return (
    <section className="forest-card" aria-labelledby="forest-title">
      <PixelStage>
        <ForestScene
          finds={forest.finds}
          findLabel={({ find }) => words.pick(words.names[find])}
          disabled={pending}
          onPick={pickStanding}
          night={moodOf(pet) === "asleep"}
          raining={forest.raining}
          pet={<PlacePet place="forest" initData={initData} pet={pet} text={text} demo={demo} />}
        />
      </PixelStage>
      <h2 className="forest-card__title" id="forest-title">{words.title}</h2>
      {forest.raining && <p className="forest-card__note">{words.raining}</p>}
      <p className="forest-card__note" role="status">{note()}</p>
      {failed && <p className="forest-card__error" role="alert">{words.failed}</p>}
      <button className="forest-card__book" type="button" onClick={() => setBookOpen(true)}>
        <img className="forest-card__book-icon" src={findImage(BOOK_ICON)} alt="" />
        {words.book.open(forest.discovered.length, forest.catalogue.length)}
      </button>
      <CollectionBookDialog
        open={bookOpen}
        title={words.book.title}
        closeLabel={text.garden.book.close}
        unknownLabel={text.garden.book.unknown}
        entries={findEntries(text, forest.catalogue, forest.discovered)}
        onClose={() => setBookOpen(false)}
      />
      <RevealDialog
        reveal={revealed && findReveal(text, forest.catalogue, revealed)}
        closeLabel={text.garden.book.close}
        doneLabel={revealed && info(revealed).price === 0 ? words.toBook : words.toBasket}
        onClose={() => setRevealed(null)}
      />
    </section>
  );
}
