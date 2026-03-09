import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { DeliveryBookingDto } from '@/application/model/dto/DeliveryBookingDto.ts';

export interface DeliveryRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  deliveryType?: string;
  tradeMode?: string;
  customerId?: number;
  customerVo?: Partial<CustomerDto>;
  shipDate?: string;
  portOfLoading?: string;
  portOfDestination?: string;
  no?: string;
  shipper?: string;
  consignee?: string;
  notifier?: string;
  loadingContact?: string;
  totalPlanQuantity?: number;
  totalStockedQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalCarton?: number;
  totalVolume?: number;
  totalValue?: number;
  transportType?: string;
  containerType?: string;
  containerQuantity?: number;
  packingDescription?: string;
  /** 装箱顺序 */
  packingSequence?: number;
  /** 订舱箱型：LCL拼箱 / FCL整箱 */
  containerMode?: string;
  /** 预排箱号 */
  prePackingNo?: string;
  /** 实际箱号 */
  actualPackingNo?: string;
  remark?: string;
  invoiceNos?: Array<string>;
  bulkShipmentId?: number;
  bulkShipmentNo?: string;
  invoiceNo?: string;
  deliveryOrderId?: number;
  deliveryBookingVo?: Partial<DeliveryBookingDto>;
  status?: string;
}