import type { CustomerVo } from '@/application/model/vo/CustomerVo.ts';
import type { FactoryVo } from '@/application/model/vo/FactoryVo.ts';
import type { ShipmentOrderGoodDto } from '@/application/model/dto/ShipmentOrderGoodDto.ts';

export interface ShipmentOrderDto {
  id?: number;
  version?: number;
  no?: string;
  loadingNo?: string;
  customerId?: number;
  customerVo?: CustomerVo;
  receiveFactoryId?: number;
  receiveFactoryVo?: FactoryVo;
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
