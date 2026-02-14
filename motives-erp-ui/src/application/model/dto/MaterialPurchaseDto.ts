import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type SupplierVo from "../vo/SupplierVo";
import type MaterialVo from "../vo/MaterialVo";
import type MaterialPurchaseContractVo from "../vo/MaterialPurchaseContractVo.ts";
import type CustomerVo from "../vo/CustomerVo";
import type MaterialPrepOrderVo from "../vo/MaterialPrepOrderVo.ts";
import type FactoryVo from "../vo/FactoryVo";

export default interface MaterialPurchaseDto {
  id?: number;
  requestId?: number;
  bulkOrderId?: number;
  supplierId?: number;
  materialId?: number;
  materialPriceId?: number;
  supplier?: SupplierVo;
  material?: MaterialVo;
  bulkOrder?: BulkOrderVo;
  preparation?: MaterialPrepOrderVo;
  customer?: CustomerVo;
  purpose?: string;
  scheduleQty?: number;
  unitPrice?: number;
  deliveryDate?: string;
  currency?: string;
  totalAmount?: number;
  contractId?: number;
  contract?: MaterialPurchaseContractVo;
  status?: string;
  remark?: string;
  receiveFactoryId?: number;
  receiveFactory?: FactoryVo;
  effectiveQty?: number;
  receivedQty?: number;
  returnedQty?: number;
  isReceived?: boolean;
}
