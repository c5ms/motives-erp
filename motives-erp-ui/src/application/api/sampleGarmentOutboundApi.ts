import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { SampleGarmentOutboundDto } from '@/application/model/dto/SampleGarmentOutboundDto.ts';
import type { SampleGarmentOutboundQuery } from '@/application/model/query/SampleGarmentOutboundQuery.ts';
import type { SampleGarmentOutboundCommand } from '@/application/model/command/SampleGarmentOutboundCommand.ts';

export interface SampleGarmentOutboundReceiveCommand {
  id: number;
  confirmRemark?: string;
}

export interface SampleGarmentOutboundCompleteCommand {
  id: number;
}

export interface SampleGarmentOutboundUpdateTrackingNosCommand {
  id: number;
  trackingNos: string;
}

const sampleGarmentOutboundApi = {
  query(params: SampleGarmentOutboundQuery, page: PageQuery) {
    return client.get<PageResult<SampleGarmentOutboundDto>>('sampleGarmentOutbound.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<SampleGarmentOutboundDto>(`sampleGarmentOutbound.getById?id=${id}`);
  },
  save(data: SampleGarmentOutboundCommand) {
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
  approve(id: number) {
    return client.post(`sampleGarmentOutbound.approve?id=${id}`);
  },
  reject(id: number) {
    return client.post(`sampleGarmentOutbound.reject?id=${id}`);
  },
  complete(data: SampleGarmentOutboundCompleteCommand) {
    return client.post('sampleGarmentOutbound.complete', data);
  },
  updateTrackingNos(data: SampleGarmentOutboundUpdateTrackingNosCommand) {
    return client.post('sampleGarmentOutbound.updateTrackingNos', data);
  },
  receive(data: SampleGarmentOutboundReceiveCommand) {
    return client.post('sampleGarmentOutbound.receive', data);
  },
  close(id: number) {
    return client.post(`sampleGarmentOutbound.close?id=${id}`);
  },
};

export { sampleGarmentOutboundApi };