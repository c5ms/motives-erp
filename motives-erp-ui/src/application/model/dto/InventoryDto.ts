import type MaterialVo from "../vo/MaterialVo";
import type StyleVo from "../vo/StyleVo";
import type SupplierVo from "../vo/SupplierVo";
import type FactoryVo from "../vo/FactoryVo";

export default interface InventoryDto {
  id?: number;
  status?: string;
  type?: string;
  materialId?: number;
  styleId?: number;
  bulkOrderId?: number;
  purchaseOrderId?: number;
  supplierId?: number;
  unitPrice?: number;
  locationType?: string;
  factoryId?: number;
  departmentId?: number;
  warehouseId?: number;
  locationSupplierId?: number;
  totalQty?: number;
  availableQty?: number;
  pendingQty?: number;
  lockedQty?: number;
  totalValue?: number;
  empty?: boolean;
  shared?: boolean;
  locked?: boolean;
  stockInTime?: string;
  stockOutTime?: string;
  material?: MaterialVo;
  style?: StyleVo;
  supplier?: SupplierVo;
  factory?: FactoryVo;
  locationSupplier?: SupplierVo;
}

