import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { ShipmentFeeDto } from '@/application/model/dto/ShipmentFeeDto.ts';

export interface ShipmentBookingDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customerVo?: Partial<CustomerDto>;
  goodType?: string;
  productName?: string;
  productNameEn?: string;
  invoiceNos?: string[];
  portOfLoading?: string;
  portOfDestination?: string;
  consignee?: string;
  consigneeEn?: string;
  consigneeAddress?: string;
  notifier?: string;
  loadingContact?: string;
  warehouseDate?: string;
  deliveryDate?: string;
  containerType?: string;
  containerQuantity?: number;
  transportType?: string;
  totalEstimatedQty?: number;
  totalEstimatedWeight?: number;
  totalEstimatedVolume?: number;
  totalActualQty?: number;
  totalActualWeight?: number;
  totalActualVolume?: number;
  packingDate?: string;
  feeAllocationMethod?: string;
  remark?: string;
  status?: string;
  fees?: Array<ShipmentFeeDto>;
  $action?: {
    edit?: boolean;
    delete?: boolean;
    submit?: boolean;
    accept?: boolean;
    complete?: boolean;
    revoke?: boolean;
    editFees?: boolean;
    linkShipmentOrders?: boolean;
  };
}