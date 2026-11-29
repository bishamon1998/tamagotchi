import "./WateringCan.css";
import type { AnimationEvent } from "react";
import wateringCan from "../../assets/garden/watering-can.png";
import waterDrop from "../../assets/garden/water-drop.png";

/** How many drops fall from the spout, one after another. */
const DROPS = 3;

/**
 * A watering can tipped over a bed, pouring a few drops onto the soil. Drawn inside the bed's button; plays once and
 * then reports the end, so the next watering can play it again.
 */
export function WateringCan({ onEnd }: { onEnd: () => void }) {
  const handleEnd = (event: AnimationEvent) => {
    if (event.target === event.currentTarget) onEnd();
  };
  return (
    <span className="watering-can" aria-hidden="true" onAnimationEnd={handleEnd}>
      <img className="watering-can__can" src={wateringCan} alt="" />
      {Array.from({ length: DROPS }, (_, index) => (
        <img key={index} className="watering-can__drop" src={waterDrop} alt="" />
      ))}
    </span>
  );
}
