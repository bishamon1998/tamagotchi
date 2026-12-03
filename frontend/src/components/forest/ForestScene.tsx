import "./ForestScene.css";
import type { ReactNode } from "react";
import type { Standing } from "../../forest/forest";
import { findImage } from "../../forest/forestArt";
import { PlaceScene } from "../places/PlaceScene";

type Props = {
  finds: Standing[];
  findLabel: (standing: Standing) => string;
  disabled: boolean;
  onPick: (standing: Standing) => void;
  /** Evening falls on the forest while the corgi sleeps, as in the garden. */
  night: boolean;
  raining: boolean;
  /** The corgi, drawn on the clearing beside the finds. */
  pet: ReactNode;
};

/** The forest with the day's mushrooms, berries and plants and the corgi; each find is a button that picks it. */
export function ForestScene({ finds, findLabel, disabled, onPick, night, raining, pet }: Props) {
  return (
    <PlaceScene className="forest-scene" night={night} raining={raining}>
      {finds.map((standing) => (
        <button
          key={standing.spot}
          className={`forest-find forest-find--spot-${standing.spot}`}
          type="button"
          aria-label={findLabel(standing)}
          disabled={disabled}
          onClick={() => onPick(standing)}
        >
          <img className="forest-find__image" src={findImage(standing.find)} alt="" />
        </button>
      ))}
      {pet}
    </PlaceScene>
  );
}
