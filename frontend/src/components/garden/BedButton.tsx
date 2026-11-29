import "./BedButton.css";
import type { Bed } from "../../garden/garden";
import { plantImage } from "../../garden/gardenArt";
import trellisImage from "../../assets/garden/trellis.png";
import { WateringCan } from "./WateringCan";

type Props = {
  bed: Bed;
  selected: boolean;
  label: string;
  /** Changes on every watering of this bed, so the can pours again; null when it is not being watered. */
  wateringId: number | null;
  onSelect: () => void;
  onWateringEnd: () => void;
};

/** A bed in the garden or the greenhouse: a button that selects it, with its trellis, its plant and the watering can. */
export function BedButton({ bed, selected, label, wateringId, onSelect, onWateringEnd }: Props) {
  return (
    <button
      className={selected ? "garden-bed garden-bed--selected" : "garden-bed"}
      type="button"
      aria-label={label}
      aria-pressed={selected}
      onClick={onSelect}
    >
      {bed.trellis && <img className="garden-bed__trellis" src={trellisImage} alt="" />}
      {bed.plant && <img className="garden-bed__plant" src={plantImage(bed.plant)} alt="" />}
      {wateringId !== null && <WateringCan key={wateringId} onEnd={onWateringEnd} />}
    </button>
  );
}
