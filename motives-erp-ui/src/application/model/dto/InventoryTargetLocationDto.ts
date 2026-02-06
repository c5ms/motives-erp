import type FactoryVo from "../vo/FactoryVo";

export default interface InventoryTargetLocationDto {
  type?: string;
  factoryId?: number;
  factory?: FactoryVo;
}
