import "./ForestCard.css";
import { useState } from "react";
import type { Messages } from "../../i18n/messages";
import { mushroomInfo, type MushroomId, type Standing } from "../../forest/forest";
import { mushroomImage } from "../../forest/forestArt";
import { mushroomEntries, mushroomReveal } from "../../forest/mushroomBook";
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

/** The book button's picture: the rarest find. */
const BOOK_ICON: MushroomId = "porcini";

/**
 * The forest, where the corgi comes along: every day a few mushrooms come up on the clearing. A picked one goes in the
 * basket for the market (a poisonous one only in the book); one found for the first time is shown up close.
 */
export function ForestCard({ initData, pet, text, demo = null }: Props) {
  const { forest, pending, failed, pick } = useForest(initData);
  const [found, setFound] = useState<MushroomId | null>(null);
  const [revealed, setRevealed] = useState<MushroomId | null>(null);
  const [bookOpen, setBookOpen] = useState(false);
  const words = text.forest;

  if (!forest) {
    return (
      <section className="forest-card">
        <p className="forest-card__note" role={failed ? "alert" : "status"}>{failed ? words.failed : text.loading}</p>
      </section>
    );
  }

  const poisonous = (mushroom: MushroomId) => mushroomInfo(forest.catalogue, mushroom).poisonous;

  /** Where the last pick went, then what to do next: tap a mushroom, or come back tomorrow. */
  function note(): string {
    const lines: string[] = [];
    if (found) lines.push((poisonous(found) ? words.poisonous : words.found)(words.mushrooms[found]));
    if (forest!.mushrooms.length === 0) lines.push(words.empty);
    else if (!found) lines.push(words.hint);
    return lines.join(" ");
  }

  async function pickStanding({ spot, mushroom }: Standing) {
    const firstFind = !forest!.discovered.includes(mushroom);
    if (!(await pick(spot))) return;
    setFound(mushroom);
    if (firstFind) setRevealed(mushroom);
  }

  return (
    <section className="forest-card" aria-labelledby="forest-title">
      <PixelStage>
        <ForestScene
          mushrooms={forest.mushrooms}
          mushroomLabel={({ mushroom }) => words.pick(words.mushrooms[mushroom])}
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
        <img className="forest-card__book-icon" src={mushroomImage(BOOK_ICON)} alt="" />
        {words.book.open(forest.discovered.length, forest.catalogue.length)}
      </button>
      <CollectionBookDialog
        open={bookOpen}
        title={words.book.title}
        closeLabel={text.garden.book.close}
        unknownLabel={text.garden.book.unknown}
        entries={mushroomEntries(text, forest.catalogue, forest.discovered)}
        onClose={() => setBookOpen(false)}
      />
      <RevealDialog
        reveal={revealed && mushroomReveal(text, forest.catalogue, revealed)}
        closeLabel={text.garden.book.close}
        doneLabel={revealed && poisonous(revealed) ? words.toBook : words.toBasket}
        onClose={() => setRevealed(null)}
      />
    </section>
  );
}
