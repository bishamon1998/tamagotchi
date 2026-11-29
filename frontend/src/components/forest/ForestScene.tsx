import "./ForestScene.css";
import type { ReactNode } from "react";
import type { Standing } from "../../forest/forest";
import { mushroomImage } from "../../forest/forestArt";
import { PlaceScene } from "../places/PlaceScene";

type Props = {
  mushrooms: Standing[];
  mushroomLabel: (standing: Standing) => string;
  disabled: boolean;
  onPick: (standing: Standing) => void;
  /** Evening falls on the forest while the corgi sleeps, as in the garden. */
  night: boolean;
  raining: boolean;
  /** The corgi, drawn on the clearing beside the mushrooms. */
  pet: ReactNode;
};

/** The forest clearing with the day's mushrooms and the corgi; each mushroom is a button that picks it. */
export function ForestScene({ mushrooms, mushroomLabel, disabled, onPick, night, raining, pet }: Props) {
  return (
    <PlaceScene className="forest-scene" night={night} raining={raining}>
      {mushrooms.map((standing) => (
        <button
          key={standing.spot}
          className={`forest-mushroom forest-mushroom--spot-${standing.spot}`}
          type="button"
          aria-label={mushroomLabel(standing)}
          disabled={disabled}
          onClick={() => onPick(standing)}
        >
          <img className="forest-mushroom__image" src={mushroomImage(standing.mushroom)} alt="" />
        </button>
      ))}
      {pet}
    </PlaceScene>
  );
}
