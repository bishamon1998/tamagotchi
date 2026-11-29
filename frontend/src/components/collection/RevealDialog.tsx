import "./RevealDialog.css";
import { ModalDialog } from "../dialog/ModalDialog";

/** A find shown up close: a flower just picked or a mushroom found for the first time. */
export type Reveal = { name: string; image: string; rarity: string; fact: string };

type Props = { reveal: Reveal | null; closeLabel: string; doneLabel: string; onClose: () => void };

/** The find up close with its name, rarity and a short note, before it goes in the basket. */
export function RevealDialog({ reveal, closeLabel, doneLabel, onClose }: Props) {
  return (
    <ModalDialog open={reveal !== null} title={reveal?.name ?? ""} closeLabel={closeLabel} onClose={onClose}>
      {reveal && (
        <div className="reveal">
          <img className="reveal__image" src={reveal.image} alt="" />
          <p className="reveal__rarity">{reveal.rarity}</p>
          <p className="reveal__fact">{reveal.fact}</p>
          <button className="reveal__done" type="button" onClick={onClose}>{doneLabel}</button>
        </div>
      )}
    </ModalDialog>
  );
}
