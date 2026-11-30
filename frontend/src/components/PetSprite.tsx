import "./PetSprite.css";
import type { AnimationEvent } from "react";
import type { PetMood } from "../pet/petNeeds";
import { SIDE_ACTIVITIES, type PlaceActivity } from "../pet/placeWander";
import type { PetReactionKind } from "../pet/usePet";
import { useStroke } from "../pet/useStroke";

type Props = {
  label: string;
  mood: PetMood;
  reaction?: PetReactionKind | null;
  onTouch: () => void;
  /** A stroke across the pet at a point on the screen (client coordinates); without it strokes are ignored. */
  onStroke?: (at: { x: number; y: number }) => void;
  onReactionEnd?: () => void;
  /** What it is doing on its own in a place; anything but sitting takes the place of the mood. */
  activity?: PlaceActivity;
  /** Side-on frames face right; turned, they face left. */
  facing?: "left" | "right";
  onActivityEnd?: () => void;
};

const ignoreStroke = () => {};

/**
 * The pet drawn from its pixel-art frames, as a button the user can tap or stroke. Between reactions it shows its
 * mood: the idle loop (breathing, ear twitch, blink), a tail wag when all is well, a sad face for a low need, or sleep.
 * A reaction (chewing, hopping, a tap, being stroked) plays once on top. Remount it (change its key) to replay the
 * same reaction. In a place it may also be busy on its own (walking, sniffing, a butterfly on its nose).
 */
export function PetSprite({
  label,
  mood,
  reaction,
  onTouch,
  onStroke = ignoreStroke,
  onReactionEnd,
  activity = "sit",
  facing = "right",
  onActivityEnd,
}: Props) {
  const stroke = useStroke(onStroke);
  // A reaction is drawn sitting, facing the user, whatever the corgi was busy with.
  const doing = reaction ? "sit" : activity;
  const side = SIDE_ACTIVITIES.includes(doing);
  const className = [
    "pet-sprite",
    doing === "sit" ? `pet-sprite--${mood}` : `pet-sprite--${doing}`,
    side && "pet-sprite--side",
    side && facing === "left" && "pet-sprite--facing-left",
    reaction && `pet-sprite--react-${reaction}`,
  ]
    .filter(Boolean)
    .join(" ");
  // A reaction may run several animations at once (a tap: frames and a hop); it ends when the last one does.
  const handleAnimationEnd = (event: AnimationEvent<HTMLButtonElement>) => {
    if (event.target !== event.currentTarget || event.currentTarget.getAnimations().length > 0) return;
    if (reaction) onReactionEnd?.();
    else if (doing !== "sit") onActivityEnd?.();
  };
  const handleClick = () => {
    if (!stroke.endsStroke()) onTouch();
  };
  return (
    <button
      className={className}
      type="button"
      aria-label={label}
      onClick={handleClick}
      onAnimationEnd={handleAnimationEnd}
      {...stroke.handlers}
    />
  );
}
