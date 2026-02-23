import type { BulkOrderVo } from "../vo/BulkOrderVo"
import type {MaterialPurchaseContractFeeDto} from "@/application/model/dto/MaterialPurchaseContractFeeDto.ts";
import type { MaterialPurchaseVo } from "../vo/MaterialPurchaseVo"
import type { MaterialVo } from "../vo/MaterialVo"
import type { MaterialPurchaseOrderVo } from "../vo/MaterialPurchaseOrderVo"
import type { CustomerVo } from "../vo/CustomerVo"
import type { FactoryVo } from "../vo/FactoryVo"

export interface MaterialPurchaseContractItemDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  purchaseId?: number;
  purchase?: MaterialPurchaseVo;
  receiver?: FactoryVo;
  material?: MaterialVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  purchaseOrderId?: number;
  purchaseOrder?: MaterialPurchaseOrderVo;
  customerId?: number;
  customer?: CustomerVo;
  fees?: MaterialPurchaseContractFeeDto[];
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  purchaseAmount?: number;
  extraAmount?: number;
}
