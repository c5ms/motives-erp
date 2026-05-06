import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { VasBomItemDto } from '@/application/model/dto/VasBomItemDto.ts';
import type { VasBomSkuDto } from '@/application/model/dto/VasBomSkuDto.ts';

export interface VasBomDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  status?: string;
  remark?: string;
  configByOrder?: boolean;
  configByColor?: boolean;
  configBySize?: boolean;
  mrpDirty?: boolean;
  mrpCalculatedAt?: string;
  skus?: Array<VasBomSkuDto>;
  orderCount?: number;
  items?: Array<VasBomItemDto>;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    addItem?: boolean;
    removeItem?: boolean;
    clearSku?: boolean;
  };
}
