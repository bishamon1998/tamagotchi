import "./BedActions.css";
import type { Messages } from "../../i18n/messages";
import { VEGETABLES, cropInfo, isFlower, type Bed, type CropInfo, type Garden, type SeedKind, type VegetableId } from "../../garden/garden";
import { bedStatus, cropName } from "../../garden/bedStatus";
import { VegetableCard, VegetableCards } from "./VegetableCard";

type Text = Messages["garden"];
type Props = {
  text: Text;
  bed: Bed;
  /** Whether the bed is in the greenhouse, where heat-loving vegetables can be planted. */
  inGreenhouse: boolean;
  garden: Pick<Garden, "seeds" | "vegetableSeeds" | "crops" | "supplies">;
  disabled: boolean;
  onPlant: (kind: SeedKind | VegetableId) => void;
  onWater: () => void;
  onPick: () => void;
  onTrellis: () => void;
  onCompost: () => void;
};

/**
 * What can be done with the selected bed: plant a flower seed packet or a vegetable seed bought at the market in an
 * empty one (a vegetable that needs the greenhouse or a trellis says so), put up a trellis, water a growing plant or
 * give it compost, pick a bloom or a ripe vegetable.
 */
export function BedActions({ text, bed, inGreenhouse, garden, disabled, onPlant, onWater, onPick, onTrellis, onCompost }: Props) {
  const plant = bed.plant;
  const vegetables = VEGETABLES.filter((vegetable) => (garden.vegetableSeeds[vegetable] ?? 0) > 0);
  const bloomedFlower = plant?.stage === "bloom" && plant.crop && isFlower(plant.crop) ? plant.crop : null;
  const { trellises, compost } = garden.supplies;
  // What stops a vegetable being planted here, if anything: the greenhouse it needs, or a trellis on this bed.
  const missing = (info: CropInfo) =>
    info.needs.find((need) => (need === "greenhouse" ? !inGreenhouse : !bed.trellis)) ?? null;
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
            {!bed.trellis && trellises > 0 && (
              <ActionButton label={text.putTrellis(trellises)} disabled={disabled} onClick={onTrellis} />
            )}
          </div>
          <p className="bed-actions__heading">{text.vegetablesTitle}</p>
          {vegetables.length === 0 && <p className="bed-actions__fact">{text.noVegetableSeeds}</p>}
          <VegetableCards>
            {vegetables.map((vegetable) => {
              const info = cropInfo(garden, vegetable);
              const need = missing(info);
              return (
                <VegetableCard
                  key={vegetable}
                  vegetable={vegetable}
                  name={cropName(text, vegetable)}
                  terms={need ? text.needs[need] : text.vegetableSeedTerms(garden.vegetableSeeds[vegetable] ?? 0, info.growDays, info.price)}
                  disabled={disabled || need !== null}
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
        {plant && plant.stage !== "bloom" && !plant.composted && compost > 0 && (
          <ActionButton label={text.compost(compost)} disabled={disabled} onClick={onCompost} />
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
