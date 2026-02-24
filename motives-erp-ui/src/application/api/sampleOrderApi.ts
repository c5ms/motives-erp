import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { SampleOrderDto } from "@/application/model/dto/SampleOrderDto"
import type { SampleOrderDeliveryDto } from "@/application/model/dto/SampleOrderDeliveryDto"
import type { SampleOrderReceiptDto } from "@/application/model/dto/SampleOrderReceiptDto"
import type { SampleOrderQuery } from "@/application/model/query/SampleOrderQuery"
import type {SampleOrderChargeDto, SampleOrderItemDto} from "@/application/model/dto/SampleOrderDto.ts";

const sampleOrderApi = {
  query(params: SampleOrderQuery, page: PageQuery) {
    return http.get<PageResult<SampleOrderDto>>("sampleOrder.query", {...params, ...page});
  },

  search(keyword: string) {
    return http.get<PageResult<SampleOrderDto>>("sampleOrder.search", {keyword: keyword || ""});
  },

  getById(id: number) {
    return http.get<SampleOrderDto>(`sampleOrder.getById?id=${id}`);
  },

  save(dto: SampleOrderDto) {
    return http.post<SampleOrderDto>("sampleOrder.save", dto);
  },

  delete(id: number) {
    return http.post(`sampleOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<SampleOrderDto>(`sampleOrder.submit?id=${id}`);
  },

  complete(id: number) {
    return http.post<SampleOrderDto>(`sampleOrder.complete?id=${id}`);
  },

  saveItems(orderId: number, items: SampleOrderItemDto[]) {
    return http.post<SampleOrderItemDto[]>(`sampleOrder.saveItems?orderId=${orderId}`, items);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return http.post(`sampleOrder.deleteItems?orderId=${orderId}`, itemIds);
  },

  saveCharges(orderId: number, charges: SampleOrderChargeDto[]) {
    return http.post<SampleOrderChargeDto[]>(`sampleOrder.saveCharges?orderId=${orderId}`, charges);
  },

  deleteCharges(orderId: number, chargeIds: number[]) {
    return http.post(`sampleOrder.deleteCharges?orderId=${orderId}`, chargeIds);
  },

  listReceipts(orderId: number) {
    return http.get<SampleOrderReceiptDto[]>(`sampleOrder.listReceipts?orderId=${orderId}`);
  },

  createReceipt(orderId: number) {
    return http.post<SampleOrderReceiptDto>(`sampleOrder.createReceipt?orderId=${orderId}`);
  },

  saveReceipt(dto: SampleOrderReceiptDto) {
    return http.post<SampleOrderReceiptDto>("sampleOrder.saveReceipt", dto);
  },

  submitReceipt(id: number) {
    return http.post<SampleOrderReceiptDto>(`sampleOrder.submitReceipt?id=${id}`);
  },

  revokeReceipt(id: number) {
    return http.post<SampleOrderReceiptDto>(`sampleOrder.revokeReceipt?id=${id}`);
  },

  deleteReceipt(id: number) {
    return http.post(`sampleOrder.deleteReceipt?id=${id}`);
  },

  listDeliveries(orderId: number) {
    return http.get<SampleOrderDeliveryDto[]>(`sampleOrder.listDeliveries?orderId=${orderId}`);
  },

  createDelivery(orderId: number) {
    return http.post<SampleOrderDeliveryDto>(`sampleOrder.createDelivery?orderId=${orderId}`);
  },

  saveDelivery(dto: SampleOrderDeliveryDto) {
    return http.post<SampleOrderDeliveryDto>("sampleOrder.saveDelivery", dto);
  },

  submitDelivery(id: number) {
    return http.post<SampleOrderDeliveryDto>(`sampleOrder.submitDelivery?id=${id}`);
  },

  cancelDelivery(id: number) {
    return http.post<SampleOrderDeliveryDto>(`sampleOrder.cancelDelivery?id=${id}`);
  },

  deleteDelivery(id: number) {
    return http.post(`sampleOrder.deleteDelivery?id=${id}`);
  }
};

export default sampleOrderApi;
