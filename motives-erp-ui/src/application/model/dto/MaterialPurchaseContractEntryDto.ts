import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialPurchaseContractEntryDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  purchaseContractId?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  purchaseQty?: number;
  effectivePurchaseQty?: number;
  settledQty?: number;
  contractUnitPrice?: number;
  purchaseAmount?: number;
  currency?: string;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  deliveryDate?: string;
  isCompleted?: boolean;
}
