import type { ExportContractItem } from '@/application/model/dto/ExportContractItem.ts';

export interface ExportContract {
  id?: number;
  contractNo?: string;
  bulkShipmentOrderId?: number;
  contractDate?: string;
  seller?: string;
  buyer?: string;
  salesConfirmationNo?: string;
  exportDate?: string;
  loadingPort?: string;
  destination?: string;
  paymentTerms?: string;
  totalAmount?: number;
  remark?: string;
  items?: Array<ExportContractItem>;
}