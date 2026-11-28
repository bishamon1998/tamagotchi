import "./BedActions.css";
import type { Messages } from "../../i18n/messages";
import { VEGETABLES, cropInfo, isFlower, type Bed, type Garden, type SeedKind, type VegetableId } from "../../garden/garden";
import { bedStatus, cropName } from "../../garden/bedStatus";
import { VegetableCard, VegetableCards } from "./VegetableCard";

type Text = Messages["garden"];
type Props = {
  text: Text;
  bed: Bed;
  garden: Pick<Garden, "seeds" | "vegetableSeeds" | "crops">;
  disabled: boolean;
  onPlant: (kind: SeedKind | VegetableId) => void;
  onWater: () => void;
  onPick: () => void;
};

/**
 * What can be done with the selected bed: plant a flower seed packet or a vegetable seed bought at the market in an empty one, water a
 * growing plant, pick a bloom or a ripe vegetable.
 */
export function BedActions({ text, bed, garden, disabled, onPlant, onWater, onPick }: Props) {
  const plant = bed.plant;
  const vegetables = VEGETABLES.filter((vegetable) => (garden.vegetableSeeds[vegetable] ?? 0) > 0);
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
          {vegetables.length === 0 && <p className="bed-actions__fact">{text.noVegetableSeeds}</p>}
          <VegetableCards>
            {vegetables.map((vegetable) => {
              const info = cropInfo(garden, vegetable);
              return (
                <VegetableCard
                  key={vegetable}
                  vegetable={vegetable}
                  name={cropName(text, vegetable)}
                  terms={text.vegetableSeedTerms(garden.vegetableSeeds[vegetable] ?? 0, info.growDays, info.price)}
                  disabled={disabled}
                  onChoose={() => onPlant(vegetable)}
                />
              );
            })}
          </VegetableCards>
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

function ActionButton({ label, disabled, onClick }: { label: string; disabled: boolean; onClick: () => void }) {
  return (
    <button className="bed-actions__button" type="button" disabled={disabled} onClick={onClick}>
      {label}
    </button>
  );
}
