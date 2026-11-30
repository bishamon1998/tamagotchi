import { useEffect, useRef, useState } from "react";
import { WALK_PX_PER_SECOND, groundEndOf, homeOf, nextPlan, sitMs, type Place, type PlaceActivity } from "./placeWander";

/** Where the corgi is in a place and what it is doing; walkMs is how long its current walk takes (0: standing). */
export type Wander = { x: number; activity: PlaceActivity; facing: "left" | "right"; walkMs: number };

type Walk = { from: number; to: number; start: number; ms: number; then: PlaceActivity };

const REDUCED_MOTION = "(prefers-reduced-motion: reduce)";

/**
 * The corgi's own life in a place while it is content: it sits a while, then walks to a spot, sniffs or stretches there
 * and walks back, or a butterfly or, after the rain, a drop lands on its nose. It stays sitting when disabled (asleep,
 * unhappy, reacting to the user) or when the user asks for less motion; stop() sits it down at once where it is.
 */
export function usePlaceWander(place: Place, enabled: boolean, wet: boolean) {
  const home = homeOf(place);
  const [wander, setWander] = useState<Wander>({ x: home, activity: "sit", facing: "left", walkMs: 0 });
  const walk = useRef<Walk | null>(null);

  const walkTo = (from: number, to: number, then: PlaceActivity) => {
    const ms = (Math.abs(to - from) / WALK_PX_PER_SECOND) * 1000;
    walk.current = { from, to, start: performance.now(), ms, then };
    setWander({ x: to, activity: "walk", facing: to < from ? "left" : "right", walkMs: ms });
  };

  const sitAt = (x: number) => setWander({ x, activity: "sit", facing: "left", walkMs: 0 });

  /** Where it is now: partway along a walk, or where it stands. */
  const currentX = () => {
    const current = walk.current;
    if (!current) return wander.x;
    const done = Math.min(1, (performance.now() - current.start) / current.ms);
    return current.from + (current.to - current.from) * done;
  };

  /** Sits down where it is now, halfway through a walk if need be. */
  const stop = () => {
    const x = currentX();
    walk.current = null;
    sitAt(x);
  };

  /** Does this at once where it is, for a tester: a walk goes to the far end of the ground, or home from there. */
  const play = (activity: Exclude<PlaceActivity, "sit">) => {
    const x = currentX();
    walk.current = null;
    if (activity !== "walk") return setWander({ x, activity, facing: "left", walkMs: 0 });
    const to = x === home ? groundEndOf(place) : home;
    if (to === x) sitAt(x);
    else walkTo(x, to, "sit");
  };

  // After sitting a while: go home first if a tap stopped it elsewhere, otherwise follow the next plan.
  useEffect(() => {
    if (!enabled || wander.activity !== "sit" || window.matchMedia(REDUCED_MOTION).matches) return;
    const timer = setTimeout(() => {
      if (wander.x !== home) return walkTo(wander.x, home, "sit");
      const plan = nextPlan(place, wet);
      if (plan.kind === "butterfly") setWander({ x: home, activity: "butterfly", facing: "left", walkMs: 0 });
      else if (plan.kind === "stay") setWander({ x: home, activity: plan.then, facing: "left", walkMs: 0 });
      else walkTo(home, plan.to, plan.then);
    }, sitMs());
    return () => clearTimeout(timer);
    // walkTo and home follow from the state and the place listed here.
  }, [enabled, wander, place, wet]);

  useEffect(() => {
    if (!enabled) stop();
    // Only when it stops being allowed to wander.
  }, [enabled]);

  /** The walk reached its spot: do what it came for, facing the beds or mushrooms on the left. */
  const arrive = () => {
    const current = walk.current;
    if (!current) return;
    walk.current = null;
    if (current.then === "sit") sitAt(current.to);
    else setWander({ x: current.to, activity: current.then, facing: "left", walkMs: 0 });
  };

  /** A one-off activity ended: walk home if it is away, otherwise sit. */
  const finish = () => {
    if (wander.x === home) sitAt(home);
    else walkTo(wander.x, home, "sit");
  };

  return { wander, stop, play, arrive, finish };
}
