import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type {MaterialPurchaseContractItemFeeDto} from "@/application/model/dto/MaterialPurchaseContractItemFeeDto.ts";
import type MaterialPurchaseVo from "../vo/MaterialPurchaseVo.ts";
import type MaterialVo from "../vo/MaterialVo.ts";
import type MaterialPrepOrderVo from "../vo/MaterialPrepOrderVo.ts";
import type CustomerVo from "../vo/CustomerVo.ts";

export interface MaterialPurchaseContractItemDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  scheduleId?: number;
  materialSchedule?: MaterialPurchaseVo;
  material?: MaterialVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  preparationId?: number;
  preparation?: MaterialPrepOrderVo;
  customerId?: number;
  customer?: CustomerVo;
  fees?: MaterialPurchaseContractItemFeeDto[];
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  extraAmount?: number;
}
