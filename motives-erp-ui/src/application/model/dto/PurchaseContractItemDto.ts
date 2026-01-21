import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type {PurchaseContractItemFeeDto} from "@/application/model/dto/PurchaseContractItemFeeDto.ts";
import type MaterialScheduleVo from "../vo/MaterialScheduleVo.ts";
import type MaterialVo from "../vo/MaterialVo.ts";
import type MaterialPreparationVo from "../vo/MaterialPreparationVo.ts";
import type CustomerVo from "../vo/CustomerVo.ts";

export interface PurchaseContractItemDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  scheduleId?: number;
  materialSchedule?: MaterialScheduleVo;
  material?: MaterialVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  preparationId?: number;
  preparation?: MaterialPreparationVo;
  customerId?: number;
  customer?: CustomerVo;
  fees?: PurchaseContractItemFeeDto[];
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  extraAmount?: number;
}

