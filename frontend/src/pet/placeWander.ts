/** The places the corgi comes along to; each has its own free ground and its own things to do. */
export type Place = "garden" | "greenhouse" | "forest";

/** What the corgi is doing on its own in a place: sitting facing the user, walking, or something seen from the side. */
export type PlaceActivity = "sit" | "walk" | "sniff" | "forage" | "stretch" | "raindrop" | "butterfly";

/** Activities drawn side-on, the corgi facing right unless turned. */
export const SIDE_ACTIVITIES: readonly PlaceActivity[] = ["walk", "sniff", "forage", "stretch", "raindrop"];

/**
 * The ground the corgi may walk on, as room-pixel x of its middle: from the edge of the beds or mushrooms to its home
 * spot right of them, where it sits. The forest has no room: its mushrooms come up right next to the corgi.
 */
const GROUND: Record<Place, { from: number; home: number }> = {
  garden: { from: 102, home: 131 },
  greenhouse: { from: 111, home: 131 },
  forest: { from: 131, home: 131 },
};

/** Side-on things it does where it stops; a butterfly lands on its nose only among the garden's flowers. */
const STOP_ACTIVITIES: Record<Place, PlaceActivity[]> = {
  garden: ["sniff", "forage", "stretch"],
  greenhouse: ["sniff", "forage", "stretch"],
  forest: ["sniff", "forage", "stretch"],
};

/** How long it sits before doing something, in milliseconds: somewhere between these two. */
export const SIT_MS = { min: 8_000, max: 16_000 };

/** Walking speed in room pixels a second: a slow stroll. */
export const WALK_PX_PER_SECOND = 10;

/** Shorter walks than this are not worth getting up for. */
const MIN_STROLL_PX = 8;

/** The share of turns in the garden when a butterfly comes instead of a stroll. */
const BUTTERFLY_CHANCE = 0.25;

/** The corgi's home spot in a place, where it sits. */
export function homeOf(place: Place): number {
  return GROUND[place].home;
}

/** The far end of the ground it may walk to, by the beds or mushrooms. */
export function groundEndOf(place: Place): number {
  return GROUND[place].from;
}

/** The next thing to do after sitting: a butterfly, a stroll to a spot and something there, or something in place. */
export type WanderPlan =
  | { kind: "butterfly" }
  | { kind: "stroll"; to: number; then: PlaceActivity }
  | { kind: "stay"; then: PlaceActivity };

/**
 * Chooses the next plan from a random number source, so the choice can be repeated in a test. On a rainy day a drop may
 * also fall on its nose wherever it stops.
 */
export function nextPlan(place: Place, wet: boolean, random: () => number = Math.random): WanderPlan {
  if (place === "garden" && random() < BUTTERFLY_CHANCE) return { kind: "butterfly" };
  const { from, home } = GROUND[place];
  const activities = wet ? [...STOP_ACTIVITIES[place], "raindrop" as const] : STOP_ACTIVITIES[place];
  const then = activities[Math.floor(random() * activities.length)];
  const to = Math.round(from + random() * (home - from));
  return home - to < MIN_STROLL_PX ? { kind: "stay", then } : { kind: "stroll", to, then };
}

/** How long sitting lasts this time. */
export function sitMs(random: () => number = Math.random): number {
  return SIT_MS.min + random() * (SIT_MS.max - SIT_MS.min);
}
