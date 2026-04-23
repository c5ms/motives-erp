import type { MaterialInvoiceCounterpartRegisterItemCommand } from "@/application/model/command/MaterialInvoiceCounterpartRegisterItemCommand.ts";

export interface MaterialInvoiceCounterpartRegisterCommand {
  id?: number;
  companyId?: number;
  paymentFactoryId?: number;
  materialInvoiceAmount?: number;
  processingInvoiceAmount?: number;
  garmentInvoiceAmount?: number;
  garmentInvoiceIds?: number[];
  remark?: string;
  bulkShipmentIds?: number[];
  registerDate?: string;
  items?: MaterialInvoiceCounterpartRegisterItemCommand[];
}