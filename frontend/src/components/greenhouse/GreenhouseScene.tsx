import "./GreenhouseScene.css";
import type { ReactNode } from "react";
import type { Bed } from "../../garden/garden";
import { PlaceScene } from "../places/PlaceScene";
import { BedButton } from "../garden/BedButton";

type Props = {
  beds: Bed[];
  selected: number | null;
  bedLabel: (bed: Bed) => string;
  onSelect: (bed: number) => void;
  /** The bed being watered right now, if any; its id changes on every watering so the can pours again. */
  watering: { bed: number; id: number } | null;
  onWateringEnd: () => void;
  /** Evening falls in the greenhouse while the corgi sleeps. */
  night: boolean;
  /** The corgi, on the brick path beside the beds. */
  pet: ReactNode;
};

/** Inside the greenhouse: its beds on the soil left of the path, and the corgi. Rain does not reach in here. */
export function GreenhouseScene({ beds, selected, bedLabel, onSelect, watering, onWateringEnd, night, pet }: Props) {
  return (
    <PlaceScene className="greenhouse-scene" night={night} raining={false}>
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
      {pet}
    </PlaceScene>
  );
}
