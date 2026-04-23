import type { CustomerVo } from "@/application/model/vo/CustomerVo.ts";
import type { StyleVo } from "@/application/model/vo/StyleVo.ts";
import type { BulkOrderVo } from "@/application/model/vo/BulkOrderVo.ts";
import type { FactoryVo } from "@/application/model/vo/FactoryVo.ts";

export interface AvailableShipmentDto {
  id?: number;
  no?: string;
  invoiceNo?: string;
  shipDate?: string;
  customer?: CustomerVo;
  style?: StyleVo;
  bulkOrder?: BulkOrderVo;
  outboundFactory?: FactoryVo;
  takingFactory?: FactoryVo;
  shipQuantity?: number;
  shippingUnitPrice?: number;
  totalAmount?: number;
  settledAmount?: number;
  totalFeeAmount?: number;
  materialCostUsd?: number;
  materialCostCny?: number;
  materialCounterpartStatus?: string;
  garmentInvoiceStatus?: string;
  isSettled?: boolean;
  isCost?: boolean;
}