import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type InventoryCollateOrderDto from "@/application/model/dto/InventoryCollateOrderDto";
import type InventoryCollateOrderQuery from "@/application/model/query/InventoryCollateOrderQuery";
import type InventoryCollateOrderSaveItemDto from "@/application/model/dto/InventoryCollateOrderSaveItemDto";

const inventoryCollateOrderApi = {
  query(params: InventoryCollateOrderQuery, page: PageQuery) {
    return http.get<PageResult<InventoryCollateOrderDto>>("inventoryCollateOrder.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<InventoryCollateOrderDto>(`inventoryCollateOrder.getById?id=${id}`);
  },

  save(order: InventoryCollateOrderDto) {
    return http.post<InventoryCollateOrderDto>("inventoryCollateOrder.save", order);
  },

  delete(id: number) {
    return http.post(`inventoryCollateOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<InventoryCollateOrderDto>(`inventoryCollateOrder.submit?id=${id}`);
  },

  completed(id: number) {
    return http.post<InventoryCollateOrderDto>(`inventoryCollateOrder.completed?id=${id}`);
  },

  saveItems(orderId: number, body: InventoryCollateOrderSaveItemDto[]) {
    return http.post(`inventoryCollateOrder.saveItems?orderId=${orderId}`, body);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return http.post(`inventoryCollateOrder.deleteItems?orderId=${orderId}`, itemIds);
  },
};

export default inventoryCollateOrderApi;
