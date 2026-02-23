import type { FactoryVo } from "../vo/FactoryVo";

export interface InventoryTargetLocationDto {
  type?: string;
  factoryId?: number;
  factory?: FactoryVo;
}
