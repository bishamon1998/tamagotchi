import "./MarketCard.css";
import type { Messages } from "../../i18n/messages";
import { VEGETABLES, cropInfo, isFlower, type ProduceId } from "../../garden/garden";
import { vegetableTerms } from "../../garden/vegetableTerms";
import { cropName } from "../../garden/bedStatus";
import { VegetableCard, VegetableCards } from "../garden/VegetableCard";
import { basketItems, produceImage, produceName, producePrice } from "../../market/produce";
import { useGarden } from "../../garden/useGarden";
import { CoinBalance } from "../coins/CoinBalance";
import { PixelStage } from "../PixelStage";
import { MarketScene } from "./MarketScene";
import basketIcon from "../../assets/icons/basket.png";

type Props = { initData: string; text: Messages };

/**
 * The market: sell picked flowers, vegetables and mushrooms for coins or take a flower home for the vase, and buy flower
 * seed packets and vegetable seeds.
 */
export function MarketCard({ initData, text }: Props) {
  const { garden, pending, failed, buy, buySupply, sell, putInVase } = useGarden(initData);
  const words = text.market;

  if (!garden) {
    return (
      <section className="market-card">
        <p className="market-card__note" role={failed ? "alert" : "status"}>{failed ? words.failed : text.loading}</p>
      </section>
    );
  }

  if (!garden.marketOpen) {
    return (
      <section className="market-card" aria-labelledby="market-title">
        <PixelStage>
          <MarketScene />
        </PixelStage>
        <h2 className="market-card__title" id="market-title">{words.title}</h2>
        <p className="market-card__note">{words.closed}</p>
      </section>
    );
  }

  const picked = basketItems(garden);
  const vase = garden.vase ? text.garden.flowers[garden.vase] : null;

  return (
    <section className="market-card" aria-labelledby="market-title">
      <PixelStage>
        <MarketScene />
      </PixelStage>
      <div className="market-card__heading">
        <h2 className="market-card__title" id="market-title">{words.title}</h2>
        <CoinBalance coins={garden.coins} label={text.coins(garden.coins)} />
      </div>

      <h3 className="market-card__section">
        <img className="market-card__section-icon" src={basketIcon} alt="" />
        {words.basket}
      </h3>
      {picked.length === 0 && <p className="market-card__note">{words.emptyBasket}</p>}
      <ul className="market-card__flowers">
        {picked.map((produce) => (
          <BasketRow
            key={produce}
            produce={produce}
            count={garden.basket[produce] ?? 0}
            price={producePrice(garden, produce)}
            text={text}
            disabled={pending}
            onSell={() => sell(produce)}
            onVase={isFlower(produce) ? () => putInVase(produce) : null}
          />
        ))}
      </ul>
      <p className="market-card__note">{vase ? words.inVase(vase) : words.emptyVase}</p>

      <h3 className="market-card__section">{words.seeds}</h3>
      <p className="market-card__note">{text.garden.seeds(garden.seeds.common, garden.seeds.rare)}</p>
      <div className="market-card__shop">
        <button type="button" disabled={pending || garden.coins < garden.prices.common} onClick={() => buy("common")}>
          {text.garden.buy.common(garden.prices.common)}
        </button>
        <button type="button" disabled={pending || garden.coins < garden.prices.rare} onClick={() => buy("rare")}>
          {text.garden.buy.rare(garden.prices.rare)}
        </button>
      </div>
      <h3 className="market-card__section">{words.supplies}</h3>
      <div className="market-card__shop">
        <button type="button" disabled={pending || garden.coins < garden.supplies.trellisPrice} onClick={() => buySupply("trellis")}>
          {words.trellis(garden.supplies.trellisPrice, garden.supplies.trellises)}
        </button>
        <button type="button" disabled={pending || garden.coins < garden.supplies.compostPrice} onClick={() => buySupply("compost")}>
          {words.compost(garden.supplies.compostPrice, garden.supplies.compost)}
        </button>
      </div>

      <h3 className="market-card__section">{words.vegetableSeeds}</h3>
      <VegetableCards>
        {VEGETABLES.map((vegetable) => {
          const info = cropInfo(garden, vegetable);
          const seedPrice = info.seedPrice ?? 0;
          const owned = garden.vegetableSeeds[vegetable] ?? 0;
          const terms = vegetableTerms(text.garden, info, text.garden.vegetableTerms(seedPrice, info.growDays, info.price));
          return (
            <VegetableCard
              key={vegetable}
              vegetable={vegetable}
              name={cropName(text.garden, vegetable)}
              terms={owned > 0 ? `${terms}. ${words.owned(owned)}` : terms}
              disabled={pending || garden.coins < seedPrice}
              onChoose={() => buy(vegetable)}
            />
          );
        })}
      </VegetableCards>
      {failed && <p className="market-card__error" role="alert">{words.failed}</p>}
    </section>
  );
}

type RowProps = {
  produce: ProduceId;
  count: number;
  price: number;
  text: Messages;
  disabled: boolean;
  onSell: () => void;
  /** Null for a vegetable or a mushroom: only flowers go in the vase. */
  onVase: (() => void) | null;
};

/** One kind of picked produce in the basket: how many, and what to do with one of them. */
function BasketRow({ produce, count, price, text, disabled, onSell, onVase }: RowProps) {
  return (
    <li className="market-card__flower">
      <img className="market-card__image" src={produceImage(produce)} alt="" />
      <span className="market-card__name">{text.market.count(produceName(text, produce), count)}</span>
      <div className="market-card__actions">
        <button type="button" disabled={disabled} onClick={onSell}>{text.market.sell(price)}</button>
        {onVase && <button type="button" disabled={disabled} onClick={onVase}>{text.market.toVase}</button>}
      </div>
    </li>
  );
}
