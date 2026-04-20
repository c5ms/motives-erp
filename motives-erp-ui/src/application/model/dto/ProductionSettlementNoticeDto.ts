export interface NoticeHeader {
  buyerName: string;
  supplierName: string;
  settlementNo: string;
  contractNo: string;
}

export interface NoticeBilling {
  name: string;
  taxId: string;
  addressPhone: string;
  bankAccount: string;
}

export interface ShipmentRow {
  shipmentNo: string;
  shipDate: string;
  shipQuantity: number;
  settledUnitPrice: number;
  settledAmount: number;
  totalFeeAmount: number;
  invoiceUnitPrice: number;
}

export interface FeeRow {
  feeType: string;
  amount: number;
  remark: string;
}

export interface ProductionSettlementNoticeDto {
  header: NoticeHeader;
  billing: NoticeBilling;
  noticeRemark: string;
  shipmentRows: ShipmentRow[];
  totalShipQuantity: number;
  totalSettledAmount: number;
  totalFeeAmount: number;
  feeRows: FeeRow[];
}
