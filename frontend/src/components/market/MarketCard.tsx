import "./MarketCard.css";
import type { Messages } from "../../i18n/messages";
import { cropInfo, isFlower, type CropId } from "../../garden/garden";
import { cropImage } from "../../garden/gardenArt";
import { cropName } from "../../garden/bedStatus";
import { useGarden } from "../../garden/useGarden";
import { CoinBalance } from "../coins/CoinBalance";
import { PixelStage } from "../PixelStage";
import { MarketScene } from "./MarketScene";
import basketIcon from "../../assets/icons/basket.png";

type Props = { initData: string; text: Messages };

/** The market: sell picked flowers and vegetables for coins or take a flower home for the vase, and buy seeds. */
export function MarketCard({ initData, text }: Props) {
  const { garden, pending, failed, buy, sell, putInVase } = useGarden(initData);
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

  const picked = garden.crops.map(({ id }) => id).filter((id) => (garden.basket[id] ?? 0) > 0);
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
        {picked.map((flower) => (
          <BasketRow
            key={flower}
            flower={flower}
            count={garden.basket[flower] ?? 0}
            price={cropInfo(garden, flower).price}
            text={text}
            disabled={pending}
            onSell={() => sell(flower)}
            onVase={isFlower(flower) ? () => putInVase(flower) : null}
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
      {failed && <p className="market-card__error" role="alert">{words.failed}</p>}
    </section>
  );
}

type RowProps = {
  flower: CropId;
  count: number;
  price: number;
  text: Messages;
  disabled: boolean;
  onSell: () => void;
  /** Null for a vegetable: only flowers go in the vase. */
  onVase: (() => void) | null;
};

/** One kind of picked crop in the basket: how many, and what to do with one of them. */
function BasketRow({ flower, count, price, text, disabled, onSell, onVase }: RowProps) {
  return (
    <li className="market-card__flower">
      <img className="market-card__image" src={cropImage(flower)} alt="" />
      <span className="market-card__name">{text.market.count(cropName(text.garden, flower), count)}</span>
      <div className="market-card__actions">
        <button type="button" disabled={disabled} onClick={onSell}>{text.market.sell(price)}</button>
        {onVase && <button type="button" disabled={disabled} onClick={onVase}>{text.market.toVase}</button>}
      </div>
    </li>
  );
}
