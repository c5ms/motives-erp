import type { ExportInvoiceItem } from '@/application/model/dto/ExportInvoiceItem.ts';

export interface ExportInvoice {
  id?: number;
  invoiceNo?: string;
  bulkShipmentOrderId?: number;
  invoiceDate?: string;
  sellerName?: string;
  sellerAddress?: string;
  importerName?: string;
  importerTin?: string;
  importerAddress?: string;
  incoterms?: string;
  paymentTerms?: string;
  currency?: string;
  bankPermitDateNo?: string;
  traderRelation?: boolean;
  proformaInvoiceNo?: string;
  buyer?: string;
  consignmentPlace?: string;
  finalDestination?: string;
  shipmentMode?: string;
  freight?: number;
  insurance?: number;
  handlingCost?: number;
  otherCharges?: number;
  discountAmount?: number;
  totalAmount?: number;
  bankerName?: string;
  bankerAddress?: string;
  remark?: string;
  items?: Array<ExportInvoiceItem>;
}