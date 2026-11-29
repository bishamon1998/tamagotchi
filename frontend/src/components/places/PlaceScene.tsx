import "./PlaceScene.css";
import type { ReactNode } from "react";

type Props = {
  /** The place's own class; it sets --scene-day and --scene-night to its day and evening pictures. */
  className: string;
  /** Evening falls while the corgi sleeps, as the lights go down at home. */
  night: boolean;
  /** Rain falls over the place on a rainy day. */
  raining: boolean;
  children: ReactNode;
};

/**
 * A place away from home (the garden, the greenhouse, the forest): its 160x100 picture with what stands in it, by day or
 * evening, in rain or not.
 */
export function PlaceScene({ className, night, raining, children }: Props) {
  return (
    <div className={night ? `place-scene place-scene--night ${className}` : `place-scene ${className}`}>
      <div className="place-scene__room">{children}</div>
      {raining && <div className="place-scene__rain" aria-hidden="true" />}
    </div>
  );
}
