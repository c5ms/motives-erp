import type { ThirdCompanyDto } from '@/application/model/dto/ThirdCompanyDto'
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto'
import type { MaterialDto } from '@/application/model/dto/MaterialDto'
import type { CustomerDto } from '@/application/model/dto/CustomerDto'

export interface MaterialTestRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  $action?: {
    edit?: boolean;
    delete?: boolean;
    submit?: boolean;
    start?: boolean;
    complete?: boolean;
    settle?: boolean;
    revoke?: boolean;
  };
  no?: string;
  testType?: string;
  testCategory?: string;
  testNature?: string;
  testItem?: string;
  isUrgent?: boolean;
  feeBearer?: string;
  testOrgId?: number;
  testOrg?: Partial<ThirdCompanyDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  materialId?: number;
  material?: Partial<MaterialDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  reportNo?: string;
  reportDate?: string;
  settlementAmount?: number;
  isSettled?: boolean;
  status?: string;
  remark?: string;
}
