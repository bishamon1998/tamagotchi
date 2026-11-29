import "./GardenScene.css";
import type { ReactNode } from "react";
import type { Bed } from "../../garden/garden";
import { PlaceScene } from "../places/PlaceScene";
import { BedButton } from "./BedButton";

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
  raining: boolean;
  /** The corgi, drawn on the lawn beside the beds. */
  pet: ReactNode;
};

/**
 * The garden with its beds and the corgi; each bed is a button that selects it and shows what grows in it. Places for
 * beds not bought yet show as unclaimed plots.
 */
export function GardenScene({ beds, maxBeds, selected, bedLabel, onSelect, watering, onWateringEnd, night, raining, pet }: Props) {
  const plots = Math.max(0, maxBeds - beds.length);
  return (
    <PlaceScene className="garden-scene" night={night} raining={raining}>
      {beds.map((bed) => (
        <BedButton
          key={bed.bed}
          bed={bed}
          selected={bed.bed === selected}
          label={bedLabel(bed)}
          wateringId={watering?.bed === bed.bed ? watering.id : null}
          onSelect={() => onSelect(bed.bed)}
          onWateringEnd={onWateringEnd}
        />
      ))}
      {Array.from({ length: plots }, (_, index) => (
        <div key={index} className="garden-plot" aria-hidden="true" />
      ))}
      {pet}
    </PlaceScene>
  );
}
