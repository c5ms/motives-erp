export interface OtherFeeBillDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  billDate?: string;
  feeType?: string;
  amount?: number;
  currency?: string;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  bulkOrderCustomerName?: string;
  userId?: number;
  deptId?: number;
  payerType?: string;
  payerCompanyId?: number;
  payerCompanyName?: string;
  payeeType?: string;
  supplierId?: number;
  supplierName?: string;
  factoryId?: number;
  factoryName?: string;
  customerId?: number;
  customerName?: string;
  forwarderId?: number;
  forwarderName?: string;
  thirdPartyCompanyId?: number;
  thirdPartyCompanyName?: string;
  remark?: string;
  status?: string;
  userName?: string;
  deptName?: string;
}

