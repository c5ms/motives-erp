import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ShipmentOrderGoodDto } from '@/application/model/dto/ShipmentOrderGoodDto.ts';

export interface ShipmentOrderDto {
  id?: number;
  version?: number;
  no?: string;
  loadingNo?: string;
  customerId?: number;
  customerVo?: Partial<CustomerDto>;
  receiveFactoryId?: number;
  receiveFactoryVo?: Partial<FactoryDto>;
  goodType?: string;
  invoiceNo?: string;
  deliveryDate?: string;
  productName?: string;
  productNameEn?: string;
  portOfLoading?: string;
  portOfDestination?: string;
  consignee?: string;
  consigneeEn?: string;
  consigneeAddress?: string;
  notifier?: string;
  loadingContact?: string;
  warehouseDate?: string;
  paymentMethod?: string;
  incoterms?: string;
  packingDate?: string;
  transportType?: string;
  containerType?: string;
  containerQuantity?: number;
  status?: string;
  feeAllocationMethod?: string;
  remark?: string;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    revoke?: boolean;
  };
  goods?: Array<ShipmentOrderGoodDto>;
}