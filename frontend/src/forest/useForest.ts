import { useEffect, useState } from "react";
import { fetchForest, pickFind } from "../api";
import type { Forest } from "./forest";

/** The forest and picking its finds. One pick at a time; each answer is the whole new forest. */
export function useForest(initData: string) {
  const [forest, setForest] = useState<Forest | null>(null);
  const [pending, setPending] = useState(false);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    fetchForest(initData).then(setForest, (error) => {
      console.error("Could not load the forest", error);
      setFailed(true);
    });
  }, [initData]);

  /** Picks the find on the spot; resolves to whether it worked. */
  async function pick(spot: number): Promise<boolean> {
    if (pending) return false;
    setPending(true);
    setFailed(false);
    try {
      setForest(await pickFind(initData, spot));
      return true;
    } catch (error) {
      console.error("Could not pick the find", error);
      setFailed(true);
      return false;
    } finally {
      setPending(false);
    }
  }

  return { forest, pending, failed, pick };
}
