import type {FactoryVo} from "../vo/FactoryVo";
import type {ProductionOrderItemDto} from "./ProductionOrderItemDto";

export interface ProductionOrderDto {
  id?: number;
  version?: number;
  no?: string;
  factoryId?: number;
  factory?: FactoryVo;
  productionMode?: string;
  type?: string;
  deliveryDate?: string;
  remark?: string;
  unitPrice?: number;
  totalAmount?: number;
  status?: string;
  createAt?: string;
  updateAt?: string;
  items?: ProductionOrderItemDto[];
}
