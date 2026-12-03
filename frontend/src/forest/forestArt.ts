import type { FindId } from "./forest";

const findArt = import.meta.glob<string>("../assets/forest/{mushrooms,berries,plants}/*.png", {
  eager: true,
  query: "?url",
  import: "default",
});

/** Each picture by the find it shows: the file is named by the find's id, whatever its folder. */
const artById = new Map(Object.entries(findArt).map(([path, url]) => [path.slice(path.lastIndexOf("/") + 1, -".png".length), url]));

/** A find's picture: one 26x36 image per mushroom, berry or plant, named by its id. */
export function findImage(find: FindId): string {
  return artById.get(find)!;
}
