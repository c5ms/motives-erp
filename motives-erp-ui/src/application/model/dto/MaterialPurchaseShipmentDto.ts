import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto.ts';
import type { MaterialPurchaseScheduleDto } from '@/application/model/dto/MaterialPurchaseScheduleDto.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';

export interface MaterialPurchaseShipmentDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  deliveryRequestId?: number;
  purchaseScheduleId?: number;
  purchaseSchedule?: Partial<MaterialPurchaseScheduleDto>;
  contractId?: number;
  contract?: Partial<MaterialPurchaseContractDto>;
  material?: Partial<MaterialDto>;
  supplier?: Partial<SupplierDto>;
  bulkOrder?: Partial<BulkOrderDto>;
  customer?: Partial<CustomerDto>;
  style?: Partial<StyleDto>;
  hsCode?: string;
  supplierCustoms?: boolean;
  warehouseNo?: string;
  shipQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  totalAmount?: number;
  isStocked?: boolean;
  emlHeadId?: number;
  emlHead?: Partial<SasNptsEmlHeadDto>;
  emlItemNo?: number;
  splitLabel?: string;
  /** 价格条款（取自采购合同） */
  incoterms?: string;
  /** 往来账户（公司抬头/卖方） */
  company?: Partial<CompanyDto>;
  brand?: string;
  inlandOrigin?: string;
  /** 项号（订舱导出排序/合并） */
  itemNo?: number;
}