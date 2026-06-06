import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';

export interface ProductionMaterialReturnDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  shipmentCount?: number;
  status?: string;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    revoke?: boolean;
    delete?: boolean;
  };
}
