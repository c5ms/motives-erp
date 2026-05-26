import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ShipmentOrderGoodDto } from '@/application/model/dto/ShipmentOrderGoodDto.ts';
import type { ShipmentBookingVo } from '@/application/model/vo/ShipmentBookingVo.ts';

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
  paymentMethod?: string;
  incoterms?: string;
  remark?: string;
  bookingId?: number;
  bookingVo?: Partial<ShipmentBookingVo>;
  status?: string;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    revoke?: boolean;
    editEstimatedGoods?: boolean;
    editActualGoods?: boolean;
    markShipped?: boolean;
    editStockInfo?: boolean;
    editFees?: boolean;
  };
  goods?: Array<ShipmentOrderGoodDto>;
}