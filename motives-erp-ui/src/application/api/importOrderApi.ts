import client from '@/framework/util/apiClient.ts';
import type { ImportOrderDto } from '@/application/model/dto/ImportOrderDto';
import type { MaterialImportDto } from '@/application/model/dto/MaterialImportDto';
import type { MaterialBondedDto } from '@/application/model/dto/MaterialBondedDto';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import type { ImportEntryDto } from '@/application/model/dto/ImportEntryDto';
import type { ImportOrderQuery } from '@/application/model/query/ImportOrderQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

interface BondedItem {
  materialImportId: number;
  bondedId?: number;
  emlHeadId: number;
  emlImgNo: number;
  bondedQty: number;
}

const importOrderApi = {
  getById(id: number) {
    return client.get<ImportOrderDto>(`importOrder.getById?id=${id}`);
  },

  query(query: ImportOrderQuery, page: PageQuery) {
    return client.get<PageResult<ImportOrderDto>>('importOrder.query', { ...query, ...page });
  },

  create(dto: ImportOrderDto) {
    return client.post<ImportOrderDto>('importOrder.create', dto);
  },

  update(id: number, dto: ImportOrderDto) {
    return client.post<ImportOrderDto>(`importOrder.update?id=${id}`, dto);
  },

  submit(id: number) {
    return client.post<ImportOrderDto>(`importOrder.submit?id=${id}`);
  },

  complete(id: number) {
    return client.post<ImportOrderDto>(`importOrder.complete?id=${id}`);
  },

  revoke(id: number) {
    return client.post<ImportOrderDto>(`importOrder.revoke?id=${id}`);
  },

  delete(id: number) {
    return client.post<void>(`importOrder.delete?id=${id}`);
  },

  addMaterialImport(importOrderId: number, dto: MaterialImportDto) {
    return client.post<MaterialImportDto>(`importOrder.addMaterialImport?importOrderId=${importOrderId}`, dto);
  },

  updateMaterialImport(importOrderId: number, materialImportId: number, dto: MaterialImportDto) {
    return client.post<MaterialImportDto>(`importOrder.updateMaterialImport?importOrderId=${importOrderId}&materialImportId=${materialImportId}`, dto);
  },

  deleteMaterialImport(importOrderId: number, materialImportId: number) {
    return client.post<void>(`importOrder.deleteMaterialImport?importOrderId=${importOrderId}&materialImportId=${materialImportId}`);
  },

  addMaterialBonded(importOrderId: number, materialImportId: number, dto: MaterialBondedDto) {
    return client.post<MaterialBondedDto>(`importOrder.addMaterialBonded?importOrderId=${importOrderId}&materialImportId=${materialImportId}`, dto);
  },

  updateMaterialBonded(importOrderId: number, materialImportId: number, bondedId: number, dto: MaterialBondedDto) {
    return client.post<MaterialBondedDto>(`importOrder.updateMaterialBonded?importOrderId=${importOrderId}&materialImportId=${materialImportId}&bondedId=${bondedId}`, dto);
  },

  deleteMaterialBonded(importOrderId: number, materialImportId: number, bondedId: number) {
    return client.post<void>(`importOrder.deleteMaterialBonded?importOrderId=${importOrderId}&materialImportId=${materialImportId}&bondedId=${bondedId}`);
  },

  addMaterialImports(importOrderId: number, items: any[]) {
    return client.post<ImportOrderDto>('importOrder.addMaterialImports?importOrderId=' + importOrderId, { items });
  },

batchSaveBondeds(importOrderId: number, items: BondedItem[]) {
    return client.post<ImportOrderDto>('importOrder.batchSaveBondeds', { importOrderId, items });
  },

  updateImportEntryAmount(importOrderId: number, importEntryId: number, declaredTotalAmount: number) {
    return client.post<ImportEntryDto>(
      `importOrder.updateImportEntryAmount?importOrderId=${importOrderId}&importEntryId=${importEntryId}&declaredTotalAmount=${declaredTotalAmount}`
    );
  },

  generateReceipts(id: number) {
    return client.post<MaterialReceiptDto[]>(`importOrder.generateReceipts?id=${id}`);
  },
};

export default importOrderApi;