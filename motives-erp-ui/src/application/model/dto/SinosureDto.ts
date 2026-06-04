export interface SinosureDto {
  id?: number;
  version?: number;
  createBy?: number;
  creator?: string;
  createDeptName?: string;
  no?: string;
  policyNo?: string;
  departureDateFrom?: string;
  departureDateTo?: string;
  status?: string;
  effectiveAt?: string;
  createAt?: string;
  updateAt?: string;
  bulkShipments?: SinosureBulkShipmentDto[];
  $action?: {
    edit?: boolean;
    delete?: boolean;
    effective?: boolean;
    revoke?: boolean;
    linkBulkShipments?: boolean;
  };
}

export interface SinosureBulkShipmentDto {
  id?: number;
  no?: string;
  customerVo?: { id?: number; shortName?: string };
  insuranceBuyerCode?: string;
  paymentMethod?: string;
  creditDays?: number;
  departureDate?: string;
  transportType?: string;
  invoiceNo?: string;
  currency?: string;
  insuredAmount?: number;
  hsCode?: string;
  $action?: {
    unlink?: boolean;
  };
}