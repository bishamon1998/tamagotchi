import "./CollectionBookDialog.css";
import { ModalDialog } from "../dialog/ModalDialog";

/** One page of a collection book: its picture and, once found, its name and a short note. */
export type BookEntry = { id: string; image: string; known: boolean; name: string; rarity: string; fact: string };

type Props = {
  open: boolean;
  title: string;
  closeLabel: string;
  /** Shown in place of the name of something not found yet. */
  unknownLabel: string;
  entries: BookEntry[];
  onClose: () => void;
};

/**
 * A collection book (flowers grown, mushrooms found): everything with its name and a short note once the user has
 * found it, a dark shape with "???" until then.
 */
export function CollectionBookDialog({ open, title, closeLabel, unknownLabel, entries, onClose }: Props) {
  return (
    <ModalDialog open={open} title={title} closeLabel={closeLabel} onClose={onClose}>
      <ul className="collection-book">
        {entries.map(({ id, image, known, name, rarity, fact }) => (
          <li key={id} className={known ? "collection-book__item" : "collection-book__item collection-book__item--unknown"}>
            <img className="collection-book__image" src={image} alt="" />
            <div className="collection-book__text">
              <span className="collection-book__name">{known ? name : unknownLabel}</span>
              <span className="collection-book__rarity">{rarity}</span>
              {known && <p className="collection-book__fact">{fact}</p>}
            </div>
          </li>
        ))}
      </ul>
    </ModalDialog>
  );
}
