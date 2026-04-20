import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto.ts';
import type { MaterialPurchaseReceiptItemDto } from '@/application/model/dto/MaterialPurchaseReceiptItemDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';

export interface DeliveryInfo {
  factoryId: number;
  factoryName?: string;
  defaultAddress?: string;
  defaultContact?: string;
  defaultPhone?: string;
  deliveryAddress?: string;
  deliveryContact?: string;
  deliveryPhone?: string;
}

export interface MaterialPurchaseReceiptDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  materialCategory?: string;
  no?: string;
  contractNo?: string;
  contractId?: number;
  contract?: Partial<MaterialPurchaseContractDto>;
  status?: string;
  isSettled?: boolean;
  invoicedAmount?: number;
  invoiceStatus?: string;
  purpose?: string;
  receiver?: string;
  batchDate?: string;
  receiveDate?: string;
  remark?: string;
  items?: Array<MaterialPurchaseReceiptItemDto>;
  deliveryInfos?: Array<DeliveryInfo>;
  $action?: {
    edit: boolean;
    submit: boolean;
    delete: boolean;
    revoke: boolean;
  };
}
