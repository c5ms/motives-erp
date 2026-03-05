import client from "@/framework/util/apiClient.ts";
import type { InventoryTransferOrderDto } from "@/application/model/dto/InventoryTransferOrderDto";
import type { InventoryTransferOrderQuery } from "@/application/model/query/InventoryTransferOrderQuery";
import type { InventoryTransferOrderItemDto } from "@/application/model/dto/InventoryTransferOrderItemDto";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const inventoryTransferOrderApi = {
  query(params: InventoryTransferOrderQuery, page: PageQuery) {
    return client.get<PageResult<InventoryTransferOrderDto>>("inventoryTransferOrder.query", {...params, ...page});
  },

  getById(id: number) {
    return client.get<InventoryTransferOrderDto>(`inventoryTransferOrder.getById?id=${id}`);
  },

  save(transfer: InventoryTransferOrderDto) {
    return client.post<InventoryTransferOrderDto>("inventoryTransferOrder.save", transfer);
  },

  delete(id: number) {
    return client.post(`inventoryTransferOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<InventoryTransferOrderDto>(`inventoryTransferOrder.submit?id=${id}`);
  },

  completed(id: number) {
    return client.post<InventoryTransferOrderDto>(`inventoryTransferOrder.completed?id=${id}`);
  },

  saveItems(transferId: number, materialTransferIds: number[]) {
    return client.post<InventoryTransferOrderItemDto[]>(`inventoryTransferOrder.saveItems?transferId=${transferId}`, materialTransferIds);
  },

  deleteItems(transferId: number, itemIds: number[]) {
    return client.post(`inventoryTransferOrder.deleteItems?transferId=${transferId}`, itemIds);
  },
};

export default inventoryTransferOrderApi;
