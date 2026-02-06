import type FactoryVo from "../vo/FactoryVo";

export default interface InventoryLocationDto {
  type?: string;
  factoryId?: number;
  factory?: FactoryVo;
  warehouseName?: string;
}
