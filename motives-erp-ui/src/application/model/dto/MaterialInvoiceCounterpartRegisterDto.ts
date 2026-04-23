import type { CompanyVo } from "@/application/model/vo/CompanyVo.ts";
import type { FactoryVo } from "@/application/model/vo/FactoryVo.ts";
import type { InvoiceDto } from "@/application/model/dto/InvoiceDto.ts";
import type { MaterialInvoiceCounterpartRegisterItemDto } from "@/application/model/dto/MaterialInvoiceCounterpartRegisterItemDto.ts";
import type { AvailableShipmentDto } from "@/application/model/dto/AvailableShipmentDto.ts";

export interface MaterialInvoiceCounterpartRegisterDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  companyId?: number;
  company?: CompanyVo;
  paymentFactoryId?: number;
  paymentFactory?: FactoryVo;
  status?: string;
  materialInvoiceAmount?: number;
  processingInvoiceAmount?: number;
  garmentInvoiceAmount?: number;
  garmentInvoiceIds?: number[];
  garmentInvoices?: InvoiceDto[];
  validationStatus?: string;
  differenceAmount?: number;
  remark?: string;
  bulkShipmentIds?: number[];
  bulkMaterialCostIds?: number[];
  registerDate?: string;
  registrant?: string;
  items?: MaterialInvoiceCounterpartRegisterItemDto[];
  availableShipments?: AvailableShipmentDto[];
}