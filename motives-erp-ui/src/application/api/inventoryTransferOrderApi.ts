import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { InventoryTransferOrderDto } from "@/application/model/dto/InventoryTransferOrderDto";
import type { InventoryTransferOrderQuery } from "@/application/model/query/InventoryTransferOrderQuery";
import type { InventoryTransferOrderItemDto } from "@/application/model/dto/InventoryTransferOrderItemDto";

const inventoryTransferOrderApi = {
  query(params: InventoryTransferOrderQuery, page: PageQuery) {
    return http.get<PageResult<InventoryTransferOrderDto>>("inventoryTransferOrder.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<InventoryTransferOrderDto>(`inventoryTransferOrder.getById?id=${id}`);
  },

  save(transfer: InventoryTransferOrderDto) {
    return http.post<InventoryTransferOrderDto>("inventoryTransferOrder.save", transfer);
  },

  delete(id: number) {
    return http.post(`inventoryTransferOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<InventoryTransferOrderDto>(`inventoryTransferOrder.submit?id=${id}`);
  },

  completed(id: number) {
    return http.post<InventoryTransferOrderDto>(`inventoryTransferOrder.completed?id=${id}`);
  },

  saveItems(transferId: number, materialTransferIds: number[]) {
    return http.post<InventoryTransferOrderItemDto[]>(`inventoryTransferOrder.saveItems?transferId=${transferId}`, materialTransferIds);
  },

  deleteItems(transferId: number, itemIds: number[]) {
    return http.post(`inventoryTransferOrder.deleteItems?transferId=${transferId}`, itemIds);
  },
};

export default inventoryTransferOrderApi;
