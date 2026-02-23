import type { MaterialVo } from "../vo/MaterialVo";
import type { SupplierVo } from "../vo/SupplierVo";
import type { BulkOrderVo } from "../vo/BulkOrderVo"
import type { FactoryVo } from "../vo/FactoryVo"
import type { MaterialPurchaseOrderVo } from "../vo/MaterialPurchaseOrderVo"

export interface MaterialPurchaseContractEntryDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  materialId?: number;
  material?: MaterialVo;
  supplierId?: number;
  supplier?: SupplierVo;
  materialColor?: string;
  materialSize?: string;
  quantity?: number;
  unitPrice?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  purchaseOrderId?: number;
  purchaseOrder?: MaterialPurchaseOrderVo;
  deliveryDate?: string;
  unitLabel?: string;
  receiveFactory?: FactoryVo;
}

