import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';
import type { PurchaseSampleDetailDto } from '@/application/model/dto/PurchaseSampleDetailDto.ts';

export interface PurchaseSampleApplicationDto {
  id?: number;
  version?: number;
  createBy?: number;
  creator?: string;
  createAt?: string;
  updateAt?: string;
  no?: string;
  sampleCategory?: string;
  applicationCategory?: string;
  purchaseManagerId?: number;
  purchaseManager?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  customerDesignated?: boolean;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  department?: string;
  bizRemark?: string;
  purchaseRemark?: string;
  currency?: string;
  expectedDeliveryDate?: string;
  customerShortName?: string;
  status?: string;
  totalAmount?: number;
  totalQuantity?: number;
  details?: Array<PurchaseSampleDetailDto>;
  paymentRequestId?: number;
  paymentRequestNo?: string;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    revoke?: boolean;
    approve?: boolean;
    reject?: boolean;
    purchaseConfirm?: boolean;
  };
}