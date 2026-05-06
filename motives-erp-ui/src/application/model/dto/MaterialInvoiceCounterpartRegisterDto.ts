import type { AvailableShipmentDto } from '@/application/model/dto/AvailableShipmentDto.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { InvoiceDto } from '@/application/model/dto/InvoiceDto.ts';
import type { MaterialInvoiceCounterpartRegisterItemDto } from '@/application/model/dto/MaterialInvoiceCounterpartRegisterItemDto.ts';

export interface MaterialInvoiceCounterpartRegisterDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  companyId?: number;
  company?: Partial<CompanyDto>;
  paymentFactoryId?: number;
  paymentFactory?: Partial<FactoryDto>;
  status?: string;
  materialInvoiceAmount?: number;
  processingInvoiceAmount?: number;
  garmentInvoiceAmount?: number;
  garmentInvoiceIds?: Array<number>;
  garmentInvoices?: Array<InvoiceDto>;
  validationStatus?: string;
  differenceAmount?: number;
  remark?: string;
  bulkShipmentIds?: Array<number>;
  bulkMaterialCostIds?: Array<number>;
  registerDate?: string;
  registrant?: string;
  items?: Array<MaterialInvoiceCounterpartRegisterItemDto>;
  availableShipments?: Array<AvailableShipmentDto>;
}
