import "./BedActions.css";
import type { Messages } from "../../i18n/messages";
import { VEGETABLES, cropInfo, isFlower, type Bed, type Garden, type SeedKind, type VegetableId } from "../../garden/garden";
import { bedStatus, cropName } from "../../garden/bedStatus";
import { cropImage } from "../../garden/gardenArt";

type Text = Messages["garden"];
type Props = {
  text: Text;
  bed: Bed;
  garden: Pick<Garden, "seeds" | "coins" | "crops">;
  disabled: boolean;
  onPlant: (kind: SeedKind | VegetableId) => void;
  onWater: () => void;
  onPick: () => void;
};

/**
 * What can be done with the selected bed: plant a flower seed packet or buy a vegetable for an empty one, water a
 * growing plant, pick a bloom or a ripe vegetable.
 */
export function BedActions({ text, bed, garden, disabled, onPlant, onWater, onPick }: Props) {
  const plant = bed.plant;
  const bloomedFlower = plant?.stage === "bloom" && plant.crop && isFlower(plant.crop) ? plant.crop : null;
  return (
    <div className="bed-actions">
      <p className="bed-actions__status">{bedStatus(text, bed, garden)}</p>
      {bloomedFlower && <p className="bed-actions__fact">{text.facts[bloomedFlower]}</p>}
      {!plant && (
        <>
          <div className="bed-actions__buttons">
            <ActionButton
              label={text.plant.common(garden.seeds.common)}
              disabled={disabled || garden.seeds.common === 0}
              onClick={() => onPlant("common")}
            />
            <ActionButton
              label={text.plant.rare(garden.seeds.rare)}
              disabled={disabled || garden.seeds.rare === 0}
              onClick={() => onPlant("rare")}
            />
          </div>
          <p className="bed-actions__heading">{text.vegetablesTitle}</p>
          <ul className="bed-actions__vegetables">
            {VEGETABLES.map((vegetable) => (
              <VegetableChoice key={vegetable} vegetable={vegetable} text={text} garden={garden} disabled={disabled} onPlant={onPlant} />
            ))}
          </ul>
        </>
      )}
      <div className="bed-actions__buttons">
        {plant && plant.stage !== "bloom" && (
          <ActionButton
            label={plant.wateredToday ? text.watered : text.water}
            disabled={disabled || plant.wateredToday}
            onClick={onWater}
          />
        )}
        {plant?.stage === "bloom" && <ActionButton label={text.pick} disabled={disabled} onClick={onPick} />}
      </div>
    </div>
  );
}

type ChoiceProps = {
  vegetable: VegetableId;
  text: Text;
  garden: Pick<Garden, "coins" | "crops">;
  disabled: boolean;
  onPlant: (kind: VegetableId) => void;
};

/** One vegetable to plant: its picture, name, seed price and days to ripen; greyed out without enough coins. */
function VegetableChoice({ vegetable, text, garden, disabled, onPlant }: ChoiceProps) {
  const info = cropInfo(garden, vegetable);
  const seedPrice = info.seedPrice ?? 0;
  return (
    <li>
      <button
        className="bed-actions__vegetable"
        type="button"
        disabled={disabled || garden.coins < seedPrice}
        onClick={() => onPlant(vegetable)}
      >
        <img className="bed-actions__vegetable-image" src={cropImage(vegetable)} alt="" />
        <span className="bed-actions__vegetable-name">{cropName(text, vegetable)}</span>
        <span className="bed-actions__vegetable-terms">{text.vegetableTerms(seedPrice, info.growDays, info.price)}</span>
      </button>
    </li>
  );
}

function ActionButton({ label, disabled, onClick }: { label: string; disabled: boolean; onClick: () => void }) {
  return (
    <button className="bed-actions__button" type="button" disabled={disabled} onClick={onClick}>
      {label}
    </button>
  );
}
