import type { CustomerVo } from "@/application/model/vo/CustomerVo"
import type { BulkOrderVo } from "@/application/model/vo/BulkOrderVo"
import type { FactoryVo } from "@/application/model/vo/FactoryVo"
import type { DeliveryRequestVo } from "@/application/model/vo/DeliveryRequestVo"
import type { ProductionScheduleVo } from "@/application/model/vo/ProductionScheduleVo"

export interface BulkShipmentDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  factoryId?: number;
  factory?: FactoryVo;
  invoiceNo?: string;
  shipDate?: string;
  paymentMethod?: string;
  transportType?: string;
  incoterms?: string;
  productionScheduleId?: number;
  deliveryRequestId?: number;
  deliveryRequest?: DeliveryRequestVo;
  deliveryOrderId?: number;
  productionSchedule?: ProductionScheduleVo;
  quantity?: number;
  grossWeight?: number;
  netWeight?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  hangingMethod?: string;
  cartonType?: string;
  cartonQuantity?: number;
  totalAmount?: number;
  packing?: string;
  remark?: string;
  status?: string;
  isFinal?: boolean;
  createAt?: string;
  updateAt?: string;
}
