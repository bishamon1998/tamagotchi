import "./VegetableCard.css";
import type { ReactNode } from "react";
import type { VegetableId } from "../../garden/garden";
import { cropImage } from "../../garden/gardenArt";

type Props = { vegetable: VegetableId; name: string; terms: string; disabled: boolean; onChoose: () => void };

/** One vegetable as a small card button: its picture, name and terms (price or seeds, days, what it sells for). */
export function VegetableCard({ vegetable, name, terms, disabled, onChoose }: Props) {
  return (
    <li>
      <button className="vegetable-card" type="button" disabled={disabled} onClick={onChoose}>
        <img className="vegetable-card__image" src={cropImage(vegetable)} alt="" />
        <span className="vegetable-card__name">{name}</span>
        <span className="vegetable-card__terms">{terms}</span>
      </button>
    </li>
  );
}

/** A row of vegetable cards, two or three across on a phone. */
export function VegetableCards({ children }: { children: ReactNode }) {
  return <ul className="vegetable-cards">{children}</ul>;
}
