import type { MaterialInvoiceCounterpartRegisterItemCommand } from '@/application/model/command/MaterialInvoiceCounterpartRegisterItemCommand.ts';

export interface MaterialInvoiceCounterpartRegisterCommand {
  id?: number;
  companyId?: number;
  paymentFactoryId?: number;
  materialInvoiceAmount?: number;
  processingInvoiceAmount?: number;
  garmentInvoiceAmount?: number;
  garmentInvoiceIds?: Array<number>;
  remark?: string;
  bulkShipmentIds?: Array<number>;
  registerDate?: string;
  items?: Array<MaterialInvoiceCounterpartRegisterItemCommand>;
}
