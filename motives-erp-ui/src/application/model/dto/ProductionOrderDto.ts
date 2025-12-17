import type FactoryVo from "../vo/FactoryVo";
import type CustomerVo from "../vo/CustomerVo";
import type {ProductionOrderItemDto} from "./ProductionOrderItemDto";
import type {ProductionContractDto} from "./ProductionContractDto";

export interface ProductionOrderDto {
  id?: number;
  version?: number;
  no?: string;
  factoryId?: number;
  factory?: FactoryVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  productionMode?: string;
  type?: string;
  deliveryDate?: string;
  remark?: string;
  totalQuantity?: number;
  status?: string;
  createAt?: string;
  updateAt?: string;
  contract?: ProductionContractDto;
  items?: ProductionOrderItemDto[];
}
