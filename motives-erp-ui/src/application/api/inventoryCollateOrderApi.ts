import client from "@/framework/util/apiClient.ts";
import type {InventoryCollateOrderDto} from "@/application/model/dto/InventoryCollateOrderDto";
import type {InventoryCollateOrderQuery} from "@/application/model/query/InventoryCollateOrderQuery";
import type {InventoryCollateOrderSaveItemDto} from "@/application/model/dto/InventoryCollateOrderSaveItemDto";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const inventoryCollateOrderApi = {
  query(params: InventoryCollateOrderQuery, page: PageQuery) {
    return client.get<PageResult<InventoryCollateOrderDto>>("inventoryCollateOrder.query", {...params, ...page});
  },

  getById(id: number) {
    return client.get<InventoryCollateOrderDto>(`inventoryCollateOrder.getById?id=${id}`);
  },

  save(order: InventoryCollateOrderDto) {
    return client.post<InventoryCollateOrderDto>("inventoryCollateOrder.save", order);
  },

  delete(id: number) {
    return client.post(`inventoryCollateOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<InventoryCollateOrderDto>(`inventoryCollateOrder.submit?id=${id}`);
  },

  completed(id: number) {
    return client.post<InventoryCollateOrderDto>(`inventoryCollateOrder.completed?id=${id}`);
  },

  saveItems(orderId: number, body: InventoryCollateOrderSaveItemDto[]) {
    return client.post(`inventoryCollateOrder.saveItems?orderId=${orderId}`, body);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return client.post(`inventoryCollateOrder.deleteItems?orderId=${orderId}`, itemIds);
  },
};

export default inventoryCollateOrderApi;
