import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto.ts';
import type { MaterialPurchaseReceiptItemDto } from '@/application/model/dto/MaterialPurchaseReceiptItemDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialPurchaseReceiptDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  materialCategory?: string;
  no?: string;
  receiveDate?: string;
  receiver?: string;
  remark?: string;
  contractNo?: string;
  contractId?: number;
  contract?: Partial<MaterialPurchaseContractDto>;
  status?: string;
  items?: Array<MaterialPurchaseReceiptItemDto>;
}