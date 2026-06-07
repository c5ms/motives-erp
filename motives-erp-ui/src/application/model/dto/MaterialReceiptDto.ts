import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto.ts';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialReceiptDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  orderNo?: string;
  purchaseOrderId?: number;
  purchaseOrder?: Partial<PurchaseOrderDto>;
  purchaseSettlement?: {
    id?: number;
    no?: string;
    status?: string;
  };
  bulkShipmentOrderId?: number;
  bulkShipmentOrderNo?: string;
  importOrderId?: number;
  importOrderNo?: string;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  companyId?: number;
  company?: Partial<CompanyDto>;
  materialCategory?: string;
  purpose?: string;
  status?: string;
  settlementProgress?: string;
  receiver?: string;
  batchDate?: string;
  remark?: string;
  items?: Array<MaterialBatchDto>;
  deliveryInfos?: Array<DeliveryInfo>;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    revoke?: boolean;
  };
}

export interface DeliveryInfo {
  factoryId?: number;
  factoryName?: string;
  defaultAddress?: string;
  defaultContact?: string;
  defaultPhone?: string;
  deliveryAddress?: string;
  deliveryContact?: string;
  deliveryPhone?: string;
}
