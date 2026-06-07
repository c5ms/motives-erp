import type { ExportPackingListItem } from '@/application/model/dto/ExportPackingListItem.ts';

export interface ExportPackingList {
  id?: number;
  packingListNo?: string;
  bulkShipmentOrderId?: number;
  invoiceNo?: string;
  invoiceDate?: string;
  invoiceCurrency?: string;
  sellerName?: string;
  sellerAddress?: string;
  importerName?: string;
  importerTin?: string;
  importerAddress?: string;
  incoterms?: string;
  paymentTerms?: string;
  bankPermitDateNo?: string;
  traderRelation?: boolean;
  proformaInvoiceNo?: string;
  buyer?: string;
  projectName?: string;
  consignee?: string;
  shippingAddress?: string;
  totalNetWeight?: number;
  totalGrossWeight?: number;
  totalPackages?: number;
  totalMeasurement?: number;
  dimension?: string;
  remark?: string;
  items?: Array<ExportPackingListItem>;
}