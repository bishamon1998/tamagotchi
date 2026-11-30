import type { PetMood } from "./petNeeds";
import type { PlaceActivity } from "./placeWander";
import type { PetReactionKind } from "./usePet";

/**
 * An animation a tester asks to see now: a reaction, a mood held on screen (null goes back to the real one), or
 * something the corgi does on its own in the garden, the greenhouse or the forest.
 */
export type PetDemoRequest =
  | { kind: "reaction"; reaction: PetReactionKind }
  | { kind: "mood"; mood: PetMood | null }
  | { kind: "activity"; activity: Exclude<PlaceActivity, "sit"> };

/** A request with an id that changes every time, so pressing the same button again replays it. */
export type PetDemo = PetDemoRequest & { id: number };
