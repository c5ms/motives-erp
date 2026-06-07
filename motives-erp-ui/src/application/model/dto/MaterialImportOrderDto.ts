import type { MaterialImportEntryDto } from './MaterialImportEntryDto';

export interface MaterialImportOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  companyId?: number;
  companyVo?: CompanyVo;
  supplierId?: number;
  supplierVo?: SupplierVo;
  currency?: string;
  goodType?: string;
  remark?: string;
  status?: string;
  materialImports?: MaterialImportDto[];
  importEntries?: MaterialImportEntryDto[];
  materialCount?: number;
  totalImportQty?: number;
  totalAmount?: number;
  $action?: any;
}

export interface MaterialImportDto {
  id?: number;
  version?: number;
  importOrderId?: number;
  purchaseScheduleId?: number;
  purchaseOrderId?: number;
  bulkOrderId?: number;
  materialId?: number;
  materialVo?: MaterialVo;
  supplierId?: number;
  supplierVo?: SupplierVo;
  receiveFactoryId?: number;
  receiveFactoryVo?: FactoryVo;
  companyId?: number;
  companyVo?: CompanyVo;
  customerId?: number;
  customerVo?: CustomerVo;
  styleId?: number;
  importQty?: number;
  packagingMethod?: string;
  purchaseCurrency?: string;
  contractUnitPrice?: number;
  customsUnitPrice?: number;
  totalAmount?: number;
  hsCode?: string;
  brand?: string;
  inlandOrigin?: string;
  isStocked?: boolean;
  isProfitLedgered?: boolean;
  materialBondeds?: MaterialBondedDto[];
}

export interface MaterialBondedDto {
  id?: number;
  version?: number;
  materialImportId?: number;
  emlHeadId?: number;
  emlImgNo?: number;
  bondedQty?: number;
  bondedAmount?: number;
  emlNo?: string;
  gdsNm?: string;
  gdeCd?: string;
  dclQty?: number;
  impQty?: number;
}

export interface MaterialVo {
  id?: number;
  code?: string;
  invoiceName?: string;
  supplierArticle?: string;
  internalArticle?: string;
  customerArticle?: string;
}

export interface SupplierVo {
  id?: number;
  shortName?: string;
  name?: string;
}

export interface FactoryVo {
  id?: number;
  name?: string;
}

export interface CompanyVo {
  id?: number;
  shortName?: string;
  name?: string;
}

export interface CustomerVo {
  id?: number;
  shortName?: string;
  name?: string;
}