import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto.ts';

export interface ExportOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  deliveryType?: string;
  incoterms?: string;
  customerId?: number;
  customerVo?: Partial<CustomerDto>;
  buyerId?: number;
  buyer?: Partial<CompanyDto>;
  sellerId?: number;
  seller?: Partial<CompanyDto>;
  businessMode?: string;
  customMaster?: string;
  ieCustom?: string;
  departureCountry?: string;
  destinationCountry?: string;
  customsDate?: string;
  deliveryDate?: string;
  portOfLoading?: string;
  portOfDestination?: string;
  no?: string;
  totalPlanQuantity?: number;
  totalStockedQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalCarton?: number;
  totalVolume?: number;
  totalValue?: number;
  remark?: string;
  invoiceNo?: string;
  deliveryOrderId?: number;
  customsAcceptanceId?: number;
  customsAcceptanceNo?: string;
  status?: string;
  shipmentOrderId?: number;
  shipmentOrderVo?: Partial<ShipmentOrderDto>;
  $action?: {
    delete?: boolean;
    complete?: boolean;
    editWarehouseFields?: boolean;
  };
}
