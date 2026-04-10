export interface MaterialTestRequestQuery {
  testType?: string;
  testCategory?: string;
  testNature?: string;
  feeBearer?: string;
  testOrgId?: number;
  bulkOrderId?: number;
  materialId?: number;
  customerId?: number;
  status?: string;
  isUrgent?: boolean;
  isSettled?: boolean;
  no?: string;
}