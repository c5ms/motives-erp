import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type {MaterialPurchaseContractFeeDto} from "@/application/model/dto/MaterialPurchaseContractFeeDto.ts";
import type MaterialPurchaseVo from "../vo/MaterialPurchaseVo.ts";
import type MaterialVo from "../vo/MaterialVo.ts";
import type MaterialPurchaseOrderVo from "../vo/MaterialPurchaseOrderVo.ts";
import type CustomerVo from "../vo/CustomerVo.ts";
import type FactoryVo from "../vo/FactoryVo.ts";

export interface MaterialPurchaseContractItemDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  scheduleId?: number;
  materialPurchase?: MaterialPurchaseVo;
  receiver?: FactoryVo;
  material?: MaterialVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  purchaseOrderId?: number;
  preparation?: MaterialPurchaseOrderVo;
  customerId?: number;
  customer?: CustomerVo;
  fees?: MaterialPurchaseContractFeeDto[];
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  purchaseAmount?: number;
  extraAmount?: number;
}
