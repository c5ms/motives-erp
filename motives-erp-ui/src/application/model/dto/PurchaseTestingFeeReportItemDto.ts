export interface PurchaseTestingFeeReportItemDto {
  paymentMonth?: string;
  deptId?: number;
  deptName?: string;
  customerId?: number;
  customerName?: string;
  supplierId?: number;
  supplierName?: string;
  currency?: string;
  garmentTestingFee?: number;
  fabricTestingFee?: number;
  accessoryTestingFee?: number;
  total?: number;
}
