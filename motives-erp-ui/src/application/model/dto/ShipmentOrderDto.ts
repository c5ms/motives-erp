import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ShipmentOrderGoodDto } from '@/application/model/dto/ShipmentOrderGoodDto.ts';

export interface ShipmentOrderDto {
  id?: number;
  version?: number;
  no?: string;
  loadingNo?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  customerShortName?: string;
  customerName?: string;
  receiveFactoryId?: number;
  receiveFactory?: Partial<FactoryDto>;
  receiveFactoryName?: string;
  goodType?: string;
  invoiceNo?: string;
  deliveryDate?: string;
  portOfLoading?: string;
  portOfDestination?: string;
  shipper?: string;
  consignee?: string;
  consigneeAddress?: string;
  notifier?: string;
  loadingContact?: string;
  transportType?: string;
  containerType?: string;
  containerQuantity?: number;
  packingDescription?: string;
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
