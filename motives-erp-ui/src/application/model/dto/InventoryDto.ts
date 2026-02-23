import type { MaterialVo } from "../vo/MaterialVo";
import type { SupplierVo } from "../vo/SupplierVo";
import type { FactoryVo } from "../vo/FactoryVo";
import type { BulkOrderVo } from "../vo/BulkOrderVo";
import type { MaterialPurchaseOrderVo } from "../vo/MaterialPurchaseOrderVo"
import type { SampleOrderVo } from "../vo/SampleOrderVo";

export interface InventoryDto {
  id?: number;
  status?: string;
  source?: string;
  type?: string;
  materialId?: number;
  supplierId?: number;
  unitPrice?: number;
  locationType?: string;
  factoryId?: number;
  locationSupplierId?: number;
  totalQty?: number;
  availableQty?: number;
  lockedQty?: number;
  totalValue?: number;
  empty?: boolean;
  shared?: boolean;
  locked?: boolean;
  stockInTime?: string;
  stockOutTime?: string;
  material?: MaterialVo;
  supplier?: SupplierVo;
  factory?: FactoryVo;
  locationSupplier?: SupplierVo;
  bulkOrder?: BulkOrderVo;
  purchaseOrder?: MaterialPurchaseOrderVo;
  sampleOrder?: SampleOrderVo;
  styleNo?: string;
  color?: string;
  size?: string;
  customerShortName?: string;
}

