import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialDevRecordDto {
  id?: number;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  devCategory?: string;
  situationRemark?: string;
}
