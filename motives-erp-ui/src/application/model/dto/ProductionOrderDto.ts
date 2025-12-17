import type FactoryVo from "../vo/FactoryVo";
import type CustomerVo from "../vo/CustomerVo";
import type CompanyProfileVo from "../vo/CompanyProfileVo";
import type {ProductionOrderItemDto} from "./ProductionOrderItemDto";
import type SysFileDto from "./SysFileDto";

export interface ProductionOrderDto {
  id?: number;
  version?: number;
  no?: string;
  factoryId?: number;
  factory?: FactoryVo;
  customerId?: number;
  customer?: CustomerVo;
  companyProfileId?: number;
  companyProfile?: CompanyProfileVo;
  styleNo?: string;
  productionMode?: string;
  type?: string;
  deliveryDate?: string;
  signingPlace?: string;
  clauseId?: number;
  clauseContent?: string;
  contractFile?: SysFileDto;
  contractNo?: string;
  contractStatus?: string;
  remark?: string;
  unitPrice?: number;
  totalAmount?: number;
  totalQuantity?: number;
  status?: string;
  createAt?: string;
  updateAt?: string;
  items?: ProductionOrderItemDto[];
}
