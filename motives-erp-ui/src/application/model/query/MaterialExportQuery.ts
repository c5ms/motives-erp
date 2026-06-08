export interface MaterialExportQuery {
  materialId?: number;
  supplierId?: number;
  companyId?: number;
  receiveFactoryId?: number;
  exportType?: string;
  isStocked?: boolean;
  isSupplierSelfDeclaration?: boolean;
}
