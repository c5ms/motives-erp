import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type SupplierVo from "../vo/SupplierVo";
import type MaterialVo from "../vo/MaterialVo";
import type PurchaseContractVo from "../vo/PurchaseContractVo";

export default interface MaterialScheduleDto {
  id?: number;
  planId?: number;
  bulkOrderId?: number;
  supplierId?: number;
  supplier?: SupplierVo;
  material?: MaterialVo;
  bulkOrder?: BulkOrderVo;
  quantity?: number;
  unitPrice?: number;
  deliveryDate?: string;
  currency?: string;
  totalAmount?: number;
  contractId?: number;
  contract?: PurchaseContractVo;
  status?: string;
  remark?: string;
  materialColor?: string;
  materialSize?: string;
}
