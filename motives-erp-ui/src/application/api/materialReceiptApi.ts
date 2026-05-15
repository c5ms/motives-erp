import client from '@/framework/util/apiClient.ts';
import type { MaterialReceiptQuery } from '@/application/model/query/MaterialReceiptQuery';
import type { MaterialReceiptDto, DeliveryInfo } from '@/application/model/dto/MaterialReceiptDto';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { MaterialReceiptSaveCommand } from '@/application/model/command/MaterialReceiptSaveCommand.ts';
import type { MaterialBatchAddCommand } from '@/application/model/command/MaterialBatchAddCommand.ts';
import type { MaterialPrepareBatchAddCommand } from '@/application/model/command/MaterialPrepareBatchAddCommand.ts';
import type { MaterialBatchUpdateCommand } from '@/application/model/command/MaterialBatchUpdateCommand.ts';
import type { MaterialReceiptDeliverySaveCommand } from '@/application/model/command/MaterialReceiptDeliverySaveCommand.ts';

const materialReceiptApi = {
  query(params: MaterialReceiptQuery, page: PageQuery) {
    return client.get<PageResult<MaterialReceiptDto>>('materialReceipt.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<MaterialReceiptDto>(`materialReceipt.getById?id=${id}`);
  },

  search(keyword: string) {
    return client.get<PageResult<MaterialReceiptDto>>('materialReceipt.search', { keyword });
  },

  save(command: MaterialReceiptSaveCommand) {
    return client.post<MaterialReceiptDto>('materialReceipt.save', command);
  },

  delete(id: number) {
    return client.post(`materialReceipt.delete?id=${id}`);
  },

  addBatch(command: MaterialBatchAddCommand) {
    return client.post<MaterialReceiptDto>('materialReceipt.addBatch', command);
  },

  addPrepareBatch(command: MaterialPrepareBatchAddCommand) {
    return client.post<MaterialReceiptDto>('materialReceipt.addPrepareBatch', command);
  },

  removeBatch(receiptId: number, batchId: number) {
    return client.post<MaterialReceiptDto>(`materialReceipt.removeBatch?receiptId=${receiptId}&batchId=${batchId}`);
  },

  updateBatches(command: MaterialBatchUpdateCommand) {
    return client.post<MaterialBatchDto[]>('materialReceipt.updateBatches', command);
  },

  submit(id: number) {
    return client.post<MaterialReceiptDto>(`materialReceipt.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<MaterialReceiptDto>(`materialReceipt.revoke?id=${id}`);
  },

  receive(id: number) {
    return client.post<MaterialReceiptDto>(`materialReceipt.receive?id=${id}`);
  },

  listAvailableProductionMaterialRequests(purchaseOrderEntryId: number) {
    return client.get<ProductionMaterialRequestDto[]>(`materialReceipt.listAvailableProductionMaterialRequests?purchaseOrderEntryId=${purchaseOrderEntryId}`);
  },

  saveDeliveryInfos(command: MaterialReceiptDeliverySaveCommand) {
    return client.post<MaterialReceiptDto>('materialReceipt.saveDeliveryInfos', command);
  },
};

export default materialReceiptApi;
