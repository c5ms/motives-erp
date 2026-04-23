import type { CompanyVo } from "@/application/model/vo/CompanyVo.ts";
import type { FactoryVo } from "@/application/model/vo/FactoryVo.ts";
import type { CustomerVo } from "@/application/model/vo/CustomerVo.ts";
import type { StyleVo } from "@/application/model/vo/StyleVo.ts";
import type { GarmentInvoiceCounterpartItemDto } from "@/application/model/dto/GarmentInvoiceCounterpartItemDto.ts";

export interface GarmentInvoiceCounterpartDto {
  id?: number;
  no?: string;
  shipmentId?: number;
  shipmentNo?: string;
  invoiceNo?: string;
  shipDate?: string;
  shipQuantity?: number;
  settledQty?: number;
  settledUnitPrice?: number;
  totalFeeAmount?: number;
  company?: CompanyVo;
  outboundFactory?: FactoryVo;
  customer?: CustomerVo;
  style?: StyleVo;
  status?: string;
  materialTotalAmount?: number;
  processingAmount?: number;
  counterpartAmount?: number;
  differenceAmount?: number;
  counterpartDate?: string;
  operator?: string;
  remark?: string;
  items?: GarmentInvoiceCounterpartItemDto[];
  canEdit?: boolean;
  canSubmit?: boolean;
  canRevoke?: boolean;
  canDelete?: boolean;
  totalInvoiceStatus?: string;
  invoicedItemCount?: number;
  uninvoicedItemCount?: number;
}