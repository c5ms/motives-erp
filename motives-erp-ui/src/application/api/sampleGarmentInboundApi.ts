import client from '@/framework/util/apiClient';
import type { PageQuery, PageResult } from '@/framework/util/Query';
import type { SampleGarmentInboundDto } from '@/application/model/dto/SampleGarmentInboundDto';
import type { SampleGarmentInboundQuery } from '@/application/model/query/SampleGarmentInboundQuery';
import type { SampleGarmentInboundCommand } from '@/application/model/command/SampleGarmentInboundCommand';
import type { CompleteItemCommand } from '@/application/model/command/CompleteItemCommand';

const sampleGarmentInboundApi = {
  query(params: SampleGarmentInboundQuery, page: PageQuery): Promise<PageResult<SampleGarmentInboundDto>> {
    return client.get<PageResult<SampleGarmentInboundDto>>('sampleGarmentInbound.query', {
      ...params,
      ...page,
    });
  },

  getById(id: number): Promise<SampleGarmentInboundDto> {
    return client.get<SampleGarmentInboundDto>('sampleGarmentInbound.getById', { id });
  },

  save(data: SampleGarmentInboundCommand): Promise<SampleGarmentInboundDto> {
    return client.post<SampleGarmentInboundDto>('sampleGarmentInbound.save', data);
  },

  delete(id: number): Promise<void> {
    return client.post<void>(`sampleGarmentInbound.delete?id=${id}`);
  },

  submit(id: number): Promise<void> {
    return client.post<void>(`sampleGarmentInbound.submit?id=${id}`);
  },

  withdraw(id: number): Promise<SampleGarmentInboundDto> {
    return client.post<SampleGarmentInboundDto>(`sampleGarmentInbound.withdraw?id=${id}`);
  },

  complete(id: number, commands: CompleteItemCommand[]): Promise<void> {
    return client.post<void>('sampleGarmentInbound.complete?id=' + id, commands);
  },

  close(id: number): Promise<void> {
    return client.post<void>('sampleGarmentInbound.close', { id });
  },
};

export default sampleGarmentInboundApi;