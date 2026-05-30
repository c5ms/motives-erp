import type { SupplierVo } from '../vo/SupplierVo';

export interface MaterialPackingDto {
  id?: number;
  version?: number;
  shipmentOrderId?: number;
  shipmentOrderNo?: string;
  shipmentBookingId?: number;
  goodType?: string;
  packingUnit?: string;
  estimatedQty?: number;
  estimatedWeight?: number;
  estimatedVolume?: number;
  actualQty?: number;
  actualWeight?: number;
  actualVolume?: number;
  isStocked?: boolean;
  responsiblePerson?: string;
  supplierId?: number;
  supplierVo?: SupplierVo;
  estimatedArrivalDate?: string;
  isWarehouseFeeOnSite?: boolean;
  latestDeliveryDate?: string;
  warehouseNo?: string;
}
