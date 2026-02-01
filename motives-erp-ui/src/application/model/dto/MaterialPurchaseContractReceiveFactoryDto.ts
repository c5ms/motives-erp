import type FactoryVo from "../vo/FactoryVo.ts";

export interface MaterialPurchaseContractReceiveFactoryDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  factoryId?: number;
  factory?: FactoryVo;
  contactName?: string;
  contactPhone?: string;
  address?: string;
  remark?: string;
}
