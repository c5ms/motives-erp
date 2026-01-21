import type FactoryVo from "./FactoryVo";
import type BulkOrderVo from "./BulkOrderVo";

export default interface ProductionScheduleVo {
  id?: number;
  quantity?: number;
  status?: string;
  deliveryDate?: string;
  unitPrice?: number;
  currency?: string;
  totalAmount?: number;
  factory?: FactoryVo;
  bulkOrder?: BulkOrderVo;
  contractId?: number;
  contractNo?: string;
}
