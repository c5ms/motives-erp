import type FactoryVo from "../vo/FactoryVo";
import type CustomerVo from "../vo/CustomerVo";
import type ProductionStockOrderRemainderDto from "./ProductionStockOrderRemainderDto";
import type ProductionStockOrderItemDto from "./ProductionStockOrderItemDto";

export default interface ProductionStockOrderDto {
  id?: number;
  version?: number;
  factoryId?: number;
  factory?: FactoryVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  remark?: string;
  status?: string;
  remainders?: ProductionStockOrderRemainderDto[];
  items?: ProductionStockOrderItemDto[];
  bulkShipmentId?: number;
  bulkShipmentNo?: string;
  createAt?: string;
  updateAt?: string;
}

