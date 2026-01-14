import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import type ProductionPlanItemDto from "@/application/model/dto/ProductionPlanItemDto.ts";

export default interface ProductionPlanDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  scheduleCompleted?: boolean;
  productionCompleted?: boolean;
  demand?: number;
  scheduled?: number;
  produced?: number;
  totalAmount?: number;
  items?: ProductionPlanItemDto[];
}
