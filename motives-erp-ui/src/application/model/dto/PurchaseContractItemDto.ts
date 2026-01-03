import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type {PurchaseContractItemFeeDto} from "@/application/model/dto/PurchaseContractItemFeeDto.ts";
import type MaterialScheduleVo from "../vo/MaterialScheduleVo.ts";
import type MaterialVo from "../vo/MaterialVo.ts";

export interface PurchaseContractItemDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  scheduleId?: number;
  materialSchedule?: MaterialScheduleVo;
  material?: MaterialVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  fees?: PurchaseContractItemFeeDto[];
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  extraAmount?: number;
}

