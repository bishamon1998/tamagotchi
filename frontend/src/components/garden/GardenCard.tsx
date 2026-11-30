import "./GardenCard.css";
import { useState } from "react";
import type { Messages } from "../../i18n/messages";
import { FLOWERS, isFlower, type Bed, type FlowerId } from "../../garden/garden";
import { useGarden } from "../../garden/useGarden";
import { bedStatus } from "../../garden/bedStatus";
import { moodOf, type PetState } from "../../pet/petNeeds";
import type { PetDemo } from "../../pet/petDemo";
import { CoinBalance } from "../coins/CoinBalance";
import { PixelStage } from "../PixelStage";
import { GardenScene } from "./GardenScene";
import { GreenhouseScene } from "../greenhouse/GreenhouseScene";
import flowerBookIcon from "../../assets/icons/flower-book.png";
import { PlacePet } from "../places/PlacePet";
import { BedActions } from "./BedActions";
import { CollectionBookDialog } from "../collection/CollectionBookDialog";
import { RevealDialog } from "../collection/RevealDialog";
import { flowerEntries, flowerReveal } from "../../garden/flowerBook";

/** The two plots the user grows things on: the garden outside, and the greenhouse with beds of its own. */
export type Plot = "garden" | "greenhouse";

/** `demo` is a tester asking to see an animation on the corgi here (see TesterPanel). */
type Props = { plot: Plot; initData: string; pet: PetState; text: Messages; demo?: PetDemo | null };

/**
 * The garden or the greenhouse, where the corgi comes along: beds to plant, water every day (rain waters the garden
 * outside) and pick (a picked flower is shown up close and goes in the basket for the market), trellises and compost,
 * and the book of flowers grown so far. Seeds and supplies are bought at the market; the greenhouse is bought here.
 */
export function GardenCard({ plot, initData, pet, text, demo = null }: Props) {
  const { garden, pending, failed, plant, water, pick, buyBed, buyGreenhouse, putTrellis, compost } = useGarden(initData);
  const [selected, setSelected] = useState<number | null>(null);
  const [bookOpen, setBookOpen] = useState(false);
  const [picked, setPicked] = useState<FlowerId | null>(null);
  const [watering, setWatering] = useState<{ bed: number; id: number } | null>(null);
  const words = text.garden;
  const outside = plot === "garden";
  const title = outside ? words.title : text.greenhouse.title;

  if (!garden) {
    return (
      <section className="garden-card">
        <p className="garden-card__note" role={failed ? "alert" : "status"}>{failed ? words.failed : text.loading}</p>
      </section>
    );
  }

  const night = moodOf(pet) === "asleep";
  const corgi = <PlacePet place={plot} initData={initData} pet={pet} text={text} wet={outside && garden.raining} demo={demo} />;
  const beds = outside ? garden.beds : garden.greenhouseBeds;
  const bed = beds.find((item) => item.bed === selected) ?? null;
  // The greenhouse's beds are numbered after the garden's, but each plot counts its own from 1.
  const firstBed = outside ? 0 : garden.maxBeds;
  const bedLabel = (item: Bed) => `${words.bed(item.bed - firstBed + 1)}: ${bedStatus(words, item, garden)}`;
  const pickBed = (item: Bed) => {
    // Only a flower is shown up close: a vegetable was known from the start.
    const crop = item.plant?.crop;
    setPicked(crop && isFlower(crop) ? crop : null);
    pick(item.bed);
  };
  const sceneProps = {
    selected,
    bedLabel,
    onSelect: setSelected,
    watering,
    onWateringEnd: () => setWatering(null),
    night,
    pet: corgi,
  };

  return (
    <section className="garden-card" aria-labelledby="garden-title">
      <PixelStage>
        {outside ? (
          <GardenScene beds={beds} maxBeds={garden.maxBeds} raining={garden.raining} {...sceneProps} />
        ) : (
          <GreenhouseScene beds={beds} {...sceneProps} />
        )}
      </PixelStage>
      <div className="garden-card__heading">
        <h2 className="garden-card__title" id="garden-title">{title}</h2>
        <CoinBalance coins={garden.coins} label={text.coins(garden.coins)} />
      </div>
      {outside && garden.raining && <p className="garden-card__note">{words.raining}</p>}
      {garden.freeSeed && <p className="garden-card__note" role="status">{words.freeSeed}</p>}
      {!outside && garden.greenhousePrice !== null ? (
        <>
          <p className="garden-card__note">{text.greenhouse.locked}</p>
          <button
            className="garden-card__book"
            type="button"
            disabled={pending || garden.coins < garden.greenhousePrice}
            onClick={buyGreenhouse}
          >
            {text.greenhouse.buy(garden.greenhousePrice)}
          </button>
        </>
      ) : bed ? (
        <BedActions
          text={words}
          bed={bed}
          inGreenhouse={!outside}
          garden={garden}
          disabled={pending}
          onPlant={(kind) => plant(bed.bed, kind)}
          onWater={() => {
            setWatering((last) => ({ bed: bed.bed, id: (last?.id ?? 0) + 1 }));
            water(bed.bed);
          }}
          onPick={() => pickBed(bed)}
          onTrellis={() => putTrellis(bed.bed)}
          onCompost={() => compost(bed.bed)}
        />
      ) : (
        <p className="garden-card__note">{words.chooseBed}</p>
      )}
      {failed && <p className="garden-card__error" role="alert">{words.failed}</p>}
      <p className="garden-card__note">{words.seeds(garden.seeds.common, garden.seeds.rare)}</p>
      {outside && garden.bedPrice !== null && (
        <button
          className="garden-card__book"
          type="button"
          disabled={pending || garden.coins < garden.bedPrice}
          onClick={buyBed}
        >
          {words.buyBed(garden.bedPrice)}
        </button>
      )}
      {outside && (
        <button className="garden-card__book" type="button" onClick={() => setBookOpen(true)}>
          <img className="garden-card__book-icon" src={flowerBookIcon} alt="" />
          {words.book.open(garden.discovered.length, FLOWERS.length)}
        </button>
      )}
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
