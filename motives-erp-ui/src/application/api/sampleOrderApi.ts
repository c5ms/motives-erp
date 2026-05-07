import client from '@/framework/util/apiClient.ts';
import type { SampleBomDto } from '@/application/model/dto/SampleBomDto';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto';
import type { SampleOrderDeliveryDto } from '@/application/model/dto/SampleOrderDeliveryDto';
import type { SampleOrderReceiptDto } from '@/application/model/dto/SampleOrderReceiptDto';
import type { SampleOrderQuery } from '@/application/model/query/SampleOrderQuery';
import type { SampleOrderChargeDto } from '@/application/model/dto/SampleOrderChargeDto.ts';
import type { SampleOrderItemDto } from '@/application/model/dto/SampleOrderItemDto.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const sampleOrderApi = {
  query(params: SampleOrderQuery, page: PageQuery) {
    return client.get<PageResult<SampleOrderDto>>('sampleOrder.query', { ...params, ...page });
  },

  search(keyword: string) {
    return client.get<PageResult<SampleOrderDto>>('sampleOrder.search', { keyword: keyword || '' });
  },

  getById(id: number) {
    return client.get<SampleOrderDto>(`sampleOrder.getById?id=${id}`);
  },

  save(dto: SampleOrderDto) {
    return client.post<SampleOrderDto>('sampleOrder.save', dto);
  },

  delete(id: number) {
    return client.post(`sampleOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<SampleOrderDto>(`sampleOrder.submit?id=${id}`);
  },

  schedule(id: number) {
    return client.post<SampleOrderDto>(`sampleOrder.schedule?id=${id}`);
  },

  startProduction(id: number) {
    return client.post<SampleOrderDto>(`sampleOrder.startProduction?id=${id}`);
  },

  qualityCheck(id: number) {
    return client.post<SampleOrderDto>(`sampleOrder.qualityCheck?id=${id}`);
  },

  complete(id: number) {
    return client.post<SampleOrderDto>(`sampleOrder.complete?id=${id}`);
  },

  saveItems(orderId: number, items: SampleOrderItemDto[]) {
    return client.post<SampleOrderItemDto[]>(`sampleOrder.saveItems?orderId=${orderId}`, items);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return client.post(`sampleOrder.deleteItems?orderId=${orderId}`, itemIds);
  },

  saveCharges(orderId: number, charges: SampleOrderChargeDto[]) {
    return client.post<SampleOrderChargeDto[]>(`sampleOrder.saveCharges?orderId=${orderId}`, charges);
  },

  deleteCharges(orderId: number, chargeIds: number[]) {
    return client.post(`sampleOrder.deleteCharges?orderId=${orderId}`, chargeIds);
  },

  listReceipts(orderId: number) {
    return client.get<SampleOrderReceiptDto[]>(`sampleOrder.listReceipts?orderId=${orderId}`);
  },

  createReceipt(orderId: number) {
    return client.post<SampleOrderReceiptDto>(`sampleOrder.createReceipt?orderId=${orderId}`);
  },

  saveReceipt(dto: SampleOrderReceiptDto) {
    return client.post<SampleOrderReceiptDto>('sampleOrder.saveReceipt', dto);
  },

  submitReceipt(id: number) {
    return client.post<SampleOrderReceiptDto>(`sampleOrder.submitReceipt?id=${id}`);
  },

  revokeReceipt(id: number) {
    return client.post<SampleOrderReceiptDto>(`sampleOrder.revokeReceipt?id=${id}`);
  },

  deleteReceipt(id: number) {
    return client.post(`sampleOrder.deleteReceipt?id=${id}`);
  },

  listDeliveries(orderId: number) {
    return client.get<SampleOrderDeliveryDto[]>(`sampleOrder.listDeliveries?orderId=${orderId}`);
  },

  createDelivery(orderId: number) {
    return client.post<SampleOrderDeliveryDto>(`sampleOrder.createDelivery?orderId=${orderId}`);
  },

  saveDelivery(dto: SampleOrderDeliveryDto) {
    return client.post<SampleOrderDeliveryDto>('sampleOrder.saveDelivery', dto);
  },

  submitDelivery(id: number) {
    return client.post<SampleOrderDeliveryDto>(`sampleOrder.submitDelivery?id=${id}`);
  },

  cancelDelivery(id: number) {
    return client.post<SampleOrderDeliveryDto>(`sampleOrder.cancelDelivery?id=${id}`);
  },

  deleteDelivery(id: number) {
    return client.post(`sampleOrder.deleteDelivery?id=${id}`);
  },

  listBoms(orderId: number) {
    return client.get<SampleBomDto[]>(`sampleOrder.listBoms?orderId=${orderId}`);
  },

  saveBom(orderId: number, bom: SampleBomDto) {
    return client.post<SampleBomDto>(`sampleOrder.saveBom?orderId=${orderId}`, bom);
  },

  saveBoms(orderId: number, boms: SampleBomDto[]) {
    return client.post<SampleBomDto[]>(`sampleOrder.saveBoms?orderId=${orderId}`, boms);
  },

  deleteBoms(orderId: number, bomIds: number[]) {
    return client.post(`sampleOrder.deleteBoms?orderId=${orderId}`, bomIds);
  },

  markBomReady(orderId: number, bomId: number) {
    return client.post<SampleBomDto>(`sampleOrder.markBomReady?orderId=${orderId}&bomId=${bomId}`);
  },

  cancelBomReady(orderId: number, bomId: number) {
    return client.post<SampleBomDto>(`sampleOrder.cancelBomReady?orderId=${orderId}&bomId=${bomId}`);
  },
};

export default sampleOrderApi;
