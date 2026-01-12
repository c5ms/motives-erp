import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type SupplierVo from "../vo/SupplierVo";
import type MaterialVo from "../vo/MaterialVo";
import type PurchaseContractVo from "../vo/PurchaseContractVo";
import type CustomerVo from "../vo/CustomerVo";
import type MaterialPreparationVo from "../vo/MaterialPreparationVo.ts";
import type FactoryVo from "../vo/FactoryVo";

export default interface MaterialScheduleDto {
  id?: number;
  planId?: number;
  bulkOrderId?: number;
  supplierId?: number;
  materialId?: number;
  supplier?: SupplierVo;
  material?: MaterialVo;
  bulkOrder?: BulkOrderVo;
  preparation?: MaterialPreparationVo;
  customer?: CustomerVo;
  purpose?: string;
  scheduleQty?: number;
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
  receiveFactoryId?: number;
  receiveFactory?: FactoryVo;
  effectiveQty?: number;
  isOverflow?: boolean;
}
