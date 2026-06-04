export interface ImportOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  goodType?: string;
  remark?: string;
  status?: string;
  materialImports?: MaterialImportDto[];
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
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  totalPackages?: number;
  packagingMethod?: string;
  purchaseCurrency?: string;
  exchangeRate?: number;
  contractUnitPrice?: number;
  customsUnitPrice?: number;
  totalAmount?: number;
  tariffRate?: number;
  tariffAmount?: number;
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
}

export interface MaterialVo {
  id?: number;
  code?: string;
  name?: string;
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