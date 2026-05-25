import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { SampleGarmentInboundDto } from '@/application/model/dto/SampleGarmentInboundDto.ts';
import type { SampleGarmentInboundQuery } from '@/application/model/query/SampleGarmentInboundQuery.ts';
import type { SampleGarmentInboundCommand } from '@/application/model/command/SampleGarmentInboundCommand.ts';

export interface SampleGarmentInboundCompleteItemCommand {
  lineId: number;
  locationRemark?: string;
}

export interface SampleGarmentInboundCompleteCommand {
  id: number;
  items: SampleGarmentInboundCompleteItemCommand[];
}

const sampleGarmentInboundApi = {
  query(params: SampleGarmentInboundQuery, page: PageQuery) {
    return client.get<PageResult<SampleGarmentInboundDto>>('sampleGarmentInbound.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<SampleGarmentInboundDto>(`sampleGarmentInbound.getById?id=${id}`);
  },
  save(data: SampleGarmentInboundCommand) {
    return client.post<SampleGarmentInboundDto>('sampleGarmentInbound.save', data);
  },
  delete(id: number) {
    return client.post(`sampleGarmentInbound.delete?id=${id}`);
  },
  submit(id: number) {
    return client.post(`sampleGarmentInbound.submit?id=${id}`);
  },
  withdraw(id: number) {
    return client.post<SampleGarmentInboundDto>(`sampleGarmentInbound.withdraw?id=${id}`);
  },
  approve(id: number) {
    return client.post(`sampleGarmentInbound.approve?id=${id}`);
  },
  reject(id: number) {
    return client.post(`sampleGarmentInbound.reject?id=${id}`);
  },
  complete(data: SampleGarmentInboundCompleteCommand) {
    return client.post('sampleGarmentInbound.complete', data);
  },
  close(id: number) {
    return client.post(`sampleGarmentInbound.close?id=${id}`);
  },
};

export { sampleGarmentInboundApi };