import "./GardenCard.css";
import { useState } from "react";
import type { Messages } from "../../i18n/messages";
import { FLOWERS, isFlower, type Bed, type FlowerId } from "../../garden/garden";
import { useGarden } from "../../garden/useGarden";
import { bedStatus } from "../../garden/bedStatus";
import { moodOf, type PetState } from "../../pet/petNeeds";
import { CoinBalance } from "../coins/CoinBalance";
import { PixelStage } from "../PixelStage";
import { GardenScene } from "./GardenScene";
import flowerBookIcon from "../../assets/icons/flower-book.png";
import { PlacePet } from "../places/PlacePet";
import { BedActions } from "./BedActions";
import { CollectionBookDialog } from "../collection/CollectionBookDialog";
import { RevealDialog } from "../collection/RevealDialog";
import { flowerEntries, flowerReveal } from "../../garden/flowerBook";

type Props = { initData: string; pet: PetState; text: Messages };

/**
 * The garden, where the corgi comes along: beds to plant, water every day and pick (a picked flower is shown up close
 * and goes in the basket for the market), and the book of flowers grown so far. Seeds are bought at the market.
 */
export function GardenCard({ initData, pet, text }: Props) {
  const { garden, pending, failed, plant, water, pick, buyBed } = useGarden(initData);
  const [selected, setSelected] = useState<number | null>(null);
  const [bookOpen, setBookOpen] = useState(false);
  const [picked, setPicked] = useState<FlowerId | null>(null);
  const [watering, setWatering] = useState<{ bed: number; id: number } | null>(null);
  const words = text.garden;

  if (!garden) {
    return (
      <section className="garden-card">
        <p className="garden-card__note" role={failed ? "alert" : "status"}>{failed ? words.failed : text.loading}</p>
      </section>
    );
  }

  const bed = selected === null ? null : garden.beds[selected];
  const bedLabel = (item: Bed) => `${words.bed(item.bed + 1)}: ${bedStatus(words, item, garden)}`;
  const pickBed = (item: Bed) => {
    // Only a flower is shown up close: a vegetable was known from the start.
    const crop = item.plant?.crop;
    setPicked(crop && isFlower(crop) ? crop : null);
    pick(item.bed);
  };

  return (
    <section className="garden-card" aria-labelledby="garden-title">
      <PixelStage>
        <GardenScene
          beds={garden.beds}
          maxBeds={garden.maxBeds}
          selected={selected}
          bedLabel={bedLabel}
          onSelect={setSelected}
          watering={watering}
          onWateringEnd={() => setWatering(null)}
          night={moodOf(pet) === "asleep"}
          pet={<PlacePet initData={initData} pet={pet} text={text} />}
        />
      </PixelStage>
      <div className="garden-card__heading">
        <h2 className="garden-card__title" id="garden-title">{words.title}</h2>
        <CoinBalance coins={garden.coins} label={text.coins(garden.coins)} />
      </div>
      {garden.freeSeed && <p className="garden-card__note" role="status">{words.freeSeed}</p>}
      {bed ? (
        <BedActions
          text={words}
          bed={bed}
          garden={garden}
          disabled={pending}
          onPlant={(kind) => plant(bed.bed, kind)}
          onWater={() => {
            setWatering((last) => ({ bed: bed.bed, id: (last?.id ?? 0) + 1 }));
            water(bed.bed);
          }}
          onPick={() => pickBed(bed)}
        />
      ) : (
        <p className="garden-card__note">{words.chooseBed}</p>
      )}
      {failed && <p className="garden-card__error" role="alert">{words.failed}</p>}
      <p className="garden-card__note">{words.seeds(garden.seeds.common, garden.seeds.rare)}</p>
      {garden.bedPrice !== null && (
        <button
          className="garden-card__book"
          type="button"
          disabled={pending || garden.coins < garden.bedPrice}
          onClick={buyBed}
        >
          {words.buyBed(garden.bedPrice)}
        </button>
      )}
      <button className="garden-card__book" type="button" onClick={() => setBookOpen(true)}>
        <img className="garden-card__book-icon" src={flowerBookIcon} alt="" />
        {words.book.open(garden.discovered.length, FLOWERS.length)}
      </button>
      <CollectionBookDialog
        open={bookOpen}
        title={words.book.title}
        closeLabel={words.book.close}
        unknownLabel={words.book.unknown}
        entries={flowerEntries(words, garden.discovered)}
        onClose={() => setBookOpen(false)}
      />
      <RevealDialog
        reveal={picked && flowerReveal(words, picked)}
        closeLabel={words.book.close}
        doneLabel={words.toBasket}
        onClose={() => setPicked(null)}
      />
    </section>
  );
}
