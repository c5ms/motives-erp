import type { BulkOrderVo } from "@/application/model/vo/BulkOrderVo";
import type { FactoryVo } from "@/application/model/vo/FactoryVo";

export interface ShipmentDto {
  id?: number;
  version?: number;
  no?: string;
  shipmentDate?: string;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  productionScheduleId?: number;
  factoryId?: number;
  factory?: FactoryVo;
  quantity?: number;
  unitPrice?: number;
  totalAmount?: number;
  currency?: string;
  status?: string;
  remark?: string;
  createAt?: string;
  updateAt?: string;
}