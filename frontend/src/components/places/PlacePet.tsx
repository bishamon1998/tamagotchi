import "./PlacePet.css";
import { useEffect, type CSSProperties, type TransitionEvent } from "react";
import type { Messages } from "../../i18n/messages";
import { moodOf, type PetState } from "../../pet/petNeeds";
import type { PetDemo } from "../../pet/petDemo";
import type { Place } from "../../pet/placeWander";
import { usePet } from "../../pet/usePet";
import { usePlaceWander } from "../../pet/usePlaceWander";
import { useStrokeHearts } from "../../pet/useStrokeHearts";
import { PetSprite } from "../PetSprite";
import { PetHearts } from "../pet/PetHearts";

type Props = {
  place: Place;
  initData: string;
  pet: PetState;
  text: Messages;
  /** Whether it rained here today: now and then a drop falls on the corgi's nose. */
  wet?: boolean;
  /** A tester asking to see an animation now: a reaction or something the corgi does here; moods stay at home. */
  demo?: PetDemo | null;
};

const ignoreCoins = () => {};

/**
 * The corgi keeps the user company in the garden, the greenhouse and the forest. It sits on the ground right of the
 * beds or mushrooms and, while content, now and then gets up to wander and sniff about. It can be tapped and stroked as
 * at home; that sits it down where it is.
 */
export function PlacePet({ place, initData, pet: initial, text, wet = false, demo = null }: Props) {
  const { pet, reaction, touch, stroke, react, endReaction } = usePet(initData, initial, ignoreCoins);
  const { scene, hearts, onStroke } = useStrokeHearts<HTMLDivElement>(stroke);
  const mood = moodOf(pet);
  const { wander, stop, play, arrive, finish } = usePlaceWander(
    place,
    !reaction && (mood === "content" || mood === "happy"),
    wet,
  );
  useEffect(() => {
    if (demo?.kind === "reaction") {
      stop();
      react(demo.reaction);
    } else if (demo?.kind === "activity") play(demo.activity);
  }, [demo]);
  const handleTransitionEnd = (event: TransitionEvent<HTMLDivElement>) => {
    if (event.target === event.currentTarget && event.propertyName === "left") arrive();
  };
  const position = { "--pet-x": wander.x, "--walk-ms": `${wander.walkMs}ms` } as CSSProperties;
  return (
    <div ref={scene} className="place-pet" style={position} onTransitionEnd={handleTransitionEnd}>
      <PetSprite
        key={reaction?.id ?? 0}
        label={text.petTouch}
        mood={mood}
        reaction={reaction?.kind}
        activity={wander.activity}
        facing={wander.facing}
        onTouch={() => {
          stop();
          touch();
        }}
        onStroke={(at) => {
          stop();
          onStroke(at);
        }}
        onReactionEnd={endReaction}
        onActivityEnd={finish}
      />
      <div className="place-pet__hearts" aria-hidden="true">
        <PetHearts hearts={hearts} />
      </div>
    </div>
  );
}
