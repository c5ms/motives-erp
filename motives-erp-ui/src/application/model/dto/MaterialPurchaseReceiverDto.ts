import type FactoryVo from "../vo/FactoryVo.ts";

export interface MaterialPurchaseReceiverDto {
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
