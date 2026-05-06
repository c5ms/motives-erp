export interface ProductionSettlementNoticeDto {
  header: {
    buyerName: string;
    supplierName: string;
    settlementNo: string;
    contractNo: string;
  };
  billing: {
    name: string;
    taxId: string;
    addressPhone: string;
    bankAccount: string;
  };
  noticeRemark: string;
  shipmentRows: Array<{
    shipmentNo: string;
    shipDate: string;
    shipQuantity: number;
    settledUnitPrice: number;
    settledAmount: number;
    totalFeeAmount: number;
    invoiceUnitPrice: number;
  }>;
  totalShipQuantity: number;
  totalSettledAmount: number;
  totalFeeAmount: number;
  feeRows: Array<{
    feeType: string;
    amount: number;
    remark: string;
  }>;
}