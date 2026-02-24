import type { MaterialPurchaseReceiptDto } from '@/application/model/dto/MaterialPurchaseReceiptDto.ts';
import type { MaterialPurchaseReturnItemDto } from '@/application/model/dto/MaterialPurchaseReturnItemDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialPurchaseReturnDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  materialCategory?: string;
  no?: string;
  returnDate?: string;
  reason?: string;
  remark?: string;
  receiptId?: number;
  receipt?: Partial<MaterialPurchaseReceiptDto>;
  status?: string;
  items?: Array<MaterialPurchaseReturnItemDto>;
}