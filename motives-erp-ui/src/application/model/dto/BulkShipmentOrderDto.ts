import type { CompanyVo } from '@/application/model/vo/CompanyVo';
import type { CustomerVo } from '@/application/model/vo/CustomerVo';
import type { ShipmentBookingVo } from '@/application/model/vo/ShipmentBookingVo.ts';
import type { ExportOrderVo } from '@/application/model/vo/ExportOrderVo.ts';

export interface BulkShipmentOrderDto {
  id?: number;
  version?: number;
  no?: string;
  loadingNo?: string;
  companyId?: number;
  companyVo?: Partial<CompanyVo>;
  overseasBuyerCompanyId?: number;
  overseasBuyerCompanyVo?: Partial<CompanyVo>;
  customerId?: number;
  customerVo?: Partial<CustomerVo>;
  businessMode?: string;
  invoiceNo?: string;
  shipmentDate?: string;
  transportType?: string;
  paymentMethod?: string;
  incoterms?: string;
  remark?: string;
  bookingId?: number;
  bookingProgress?: string;
  exportProgress?: string;
  bookingVo?: Partial<ShipmentBookingVo>;
  exportOrderVo?: Partial<ExportOrderVo>;
  status?: string;
  $action?: {
    edit?: boolean;
    delete?: boolean;
    complete?: boolean;
    revoke?: boolean;
    editFees?: boolean;
    editBulks?: boolean;
    applyForBooking?: boolean;
    applyForCustoms?: boolean;
    activateBooking?: boolean;
    activateExport?: boolean;
  };
}
