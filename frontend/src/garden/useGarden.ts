import { useEffect, useState } from "react";
import {
  buyBed,
  buyGreenhouse,
  buySeed,
  buySupply,
  compostBed,
  fetchGarden,
  pickFlower,
  plantSeed,
  putInVase,
  putTrellis,
  sellProduce,
  waterBed,
  type Supply,
} from "../api";
import type { FlowerId, Garden, ProduceId, SeedKind, VegetableId } from "./garden";

/** The garden and its actions. One action at a time; each answer is the whole new garden. */
export function useGarden(initData: string) {
  const [garden, setGarden] = useState<Garden | null>(null);
  const [pending, setPending] = useState(false);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    fetchGarden(initData).then(setGarden, (error) => {
      console.error("Could not load the garden", error);
      setFailed(true);
    });
  }, [initData]);

  async function run(action: () => Promise<Garden>) {
    if (pending) return;
    setPending(true);
    setFailed(false);
    try {
      setGarden(await action());
    } catch (error) {
      console.error("Garden action failed", error);
      setFailed(true);
    } finally {
      setPending(false);
    }
  }

  return {
    garden,
    pending,
    failed,
    buy: (kind: SeedKind | VegetableId) => run(() => buySeed(initData, kind)),
    buyBed: () => run(() => buyBed(initData)),
    buyGreenhouse: () => run(() => buyGreenhouse(initData)),
    buySupply: (supply: Supply) => run(() => buySupply(initData, supply)),
    putTrellis: (bed: number) => run(() => putTrellis(initData, bed)),
    compost: (bed: number) => run(() => compostBed(initData, bed)),
    plant: (bed: number, kind: SeedKind | VegetableId) => run(() => plantSeed(initData, bed, kind)),
    water: (bed: number) => run(() => waterBed(initData, bed)),
    pick: (bed: number) => run(() => pickFlower(initData, bed)),
    sell: (produce: ProduceId) => run(() => sellProduce(initData, produce)),
    putInVase: (flower: FlowerId) => run(() => putInVase(initData, flower)),
  };
}
