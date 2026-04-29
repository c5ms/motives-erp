import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto.ts';
import type { MaterialPurchaseReceiptItemDto } from '@/application/model/dto/MaterialPurchaseReceiptItemDto.ts';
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
  receiptItemId?: number;
  receiptItem?: Partial<MaterialPurchaseReceiptItemDto>;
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
  adjustedAmount?: number;
  contractUnitPrice?: number;
  settledUnitPrice?: number;
  costRate?: number;
  exchangeRate?: number;
  cnyExchangeRate?: number;
  currency?: string;
  profitRateId?: number;
  /** 成本单价 = invoiceUnitPrice || contractUnitPrice */
  costUnitPrice?: number;
  /** 报关单价 = 成本单价 / 成本率 */
  customsUnitPrice?: number;
  /** 清关单价 = 成本单价 */
  clearanceUnitPrice?: number;
  /** 报关税率(%) */
  customsTaxRate?: number;
  /** 报关税金 = 清关单价 × 税率 × 数量（按合同币种） */
  customsTaxAmount?: number;
  isStocked?: boolean;
  cnyAmount?: number;
  emlHeadId?: number;
  emlHead?: Partial<SasNptsEmlHeadDto>;
  emlItemNo?: number;
  splitLabel?: string;
  incoterms?: string;
  company?: Partial<CompanyDto>;
  brand?: string;
  inlandOrigin?: string;
  /** 项号（订舱导出排序/合并） */
  itemNo?: number;
  /** 分摊费用（原币），费用分摊确认后写入 */
  allocatedShippingCost?: number;
  /** 分摊费用（美元），用于成本核算统一计算 */
  allocatedShippingCostUsd?: number;
}
