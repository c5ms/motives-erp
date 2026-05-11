import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { SampleGarmentInboundDto, SampleGarmentOutboundDto, SampleGarmentBorrowDto, SampleGarmentBorrowRecordDto, SampleGarmentBorrowRecordQuery } from '@/application/model/dto/SampleGarmentDto.ts';

export interface SampleGarmentInboundQuery {
  noKeyword?: string;
  status?: string;
  operationType?: string;
  stockId?: number;
}

export interface SampleGarmentOutboundQuery {
  noKeyword?: string;
  status?: string;
  stockId?: number;
}

export interface SampleGarmentBorrowQuery {
  noKeyword?: string;
  status?: string;
  borrowerKeyword?: string;
  borrowObject?: string;
  customerId?: number;
  factoryId?: number;
  supplierId?: number;
  borrowDateFrom?: string;
  borrowDateTo?: string;
  returnDueDateFrom?: string;
  returnDueDateTo?: string;
  overdue?: boolean;
  stockId?: number;
}

const sampleGarmentInboundApi = {
  query(params: SampleGarmentInboundQuery, page: PageQuery) {
    return client.get<PageResult<SampleGarmentInboundDto>>('sampleGarmentInbound.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<SampleGarmentInboundDto>(`sampleGarmentInbound.getById?id=${id}`);
  },
  save(data: any) {
    return client.post<SampleGarmentInboundDto>('sampleGarmentInbound.save', data);
  },
  delete(id: number) {
    return client.post(`sampleGarmentInbound.delete?id=${id}`);
  },
  submit(id: number) {
    return client.post(`sampleGarmentInbound.submit?id=${id}`);
  },
};

const sampleGarmentOutboundApi = {
  query(params: SampleGarmentOutboundQuery, page: PageQuery) {
    return client.get<PageResult<SampleGarmentOutboundDto>>('sampleGarmentOutbound.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<SampleGarmentOutboundDto>(`sampleGarmentOutbound.getById?id=${id}`);
  },
  save(data: any) {
    return client.post<SampleGarmentOutboundDto>('sampleGarmentOutbound.save', data);
  },
  delete(id: number) {
    return client.post(`sampleGarmentOutbound.delete?id=${id}`);
  },
  submit(id: number) {
    return client.post(`sampleGarmentOutbound.submit?id=${id}`);
  },
  withdraw(id: number) {
    return client.post<SampleGarmentOutboundDto>(`sampleGarmentOutbound.withdraw?id=${id}`);
  },
  complete(data: any) {
    return client.post('sampleGarmentOutbound.complete', data);
  },
  confirm(data: any) {
    return client.post('sampleGarmentOutbound.confirm', data);
  },
};

const sampleGarmentBorrowApi = {
  query(params: SampleGarmentBorrowQuery, page: PageQuery) {
    return client.get<PageResult<SampleGarmentBorrowDto>>('sampleGarmentBorrow.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<SampleGarmentBorrowDto>(`sampleGarmentBorrow.getById?id=${id}`);
  },
  save(data: any) {
    return client.post<SampleGarmentBorrowDto>('sampleGarmentBorrow.save', data);
  },
  delete(id: number) {
    return client.post(`sampleGarmentBorrow.delete?id=${id}`);
  },
  submit(id: number) {
    return client.post(`sampleGarmentBorrow.submit?id=${id}`);
  },
  complete(data: any) {
    return client.post('sampleGarmentBorrow.complete', data);
  },
  confirmReceived(data: any) {
    return client.post('sampleGarmentBorrow.confirmReceived', data);
  },
  giveBack(data: any) {
    return client.post('sampleGarmentBorrow.giveBack', data);
  },
  confirmLost(data: any) {
    return client.post('sampleGarmentBorrow.confirmLost', data);
  },
  extendDueDate(id: number, newDueDate: string) {
    return client.post(`sampleGarmentBorrow.extendDueDate?id=${id}&newDueDate=${newDueDate}`);
  },
  queryByStockId(stockId: number) {
    return client.get<SampleGarmentBorrowDto[]>(`sampleGarmentBorrow.queryByStockId?stockId=${stockId}`);
  },
  getRecords(borrowId: number) {
    return client.get<SampleGarmentBorrowRecordDto[]>(`sampleGarmentBorrow.getRecords?borrowId=${borrowId}`);
  },
  queryRecords(params: SampleGarmentBorrowRecordQuery, page: PageQuery) {
    return client.get<PageResult<SampleGarmentBorrowRecordDto>>('sampleGarmentBorrow.queryRecords', { ...params, ...page });
  },
};

export { sampleGarmentInboundApi, sampleGarmentOutboundApi, sampleGarmentBorrowApi };