import "./GardenScene.css";
import type { ReactNode } from "react";
import type { Bed } from "../../garden/garden";
import { plantImage } from "../../garden/gardenArt";
import { WateringCan } from "./WateringCan";

type Props = {
  beds: Bed[];
  /** How many beds the garden has room for; the ones not bought yet show as unclaimed plots. */
  maxBeds: number;
  selected: number | null;
  bedLabel: (bed: Bed) => string;
  onSelect: (bed: number) => void;
  /** The bed being watered right now, if any; its id changes on every watering so the can pours again. */
  watering: { bed: number; id: number } | null;
  onWateringEnd: () => void;
  /** Evening falls on the garden while the corgi sleeps, as the lights go down at home. */
  night: boolean;
  /** The corgi, drawn on the lawn beside the beds. */
  pet: ReactNode;
};

/**
 * The garden with its beds and the corgi; each bed is a button that selects it and shows what grows in it. Places for
 * beds not bought yet show as unclaimed plots.
 */
export function GardenScene({ beds, maxBeds, selected, bedLabel, onSelect, watering, onWateringEnd, night, pet }: Props) {
  const plots = Math.max(0, maxBeds - beds.length);
  return (
    <div className={night ? "garden-scene garden-scene--night" : "garden-scene"}>
      <div className="garden-scene__room">
        {beds.map((bed) => (
          <button
            key={bed.bed}
            className={bed.bed === selected ? "garden-bed garden-bed--selected" : "garden-bed"}
            type="button"
            aria-label={bedLabel(bed)}
            aria-pressed={bed.bed === selected}
            onClick={() => onSelect(bed.bed)}
          >
            {bed.plant && <img className="garden-bed__plant" src={plantImage(bed.plant)} alt="" />}
            {watering?.bed === bed.bed && <WateringCan key={watering.id} onEnd={onWateringEnd} />}
          </button>
        ))}
        {Array.from({ length: plots }, (_, index) => (
          <div key={index} className="garden-plot" aria-hidden="true" />
        ))}
        {pet}
      </div>
    </div>
  );
}
