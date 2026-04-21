import client from '@/framework/util/apiClient.ts';
import type { SampleUsageDto } from '@/application/model/dto/SampleUsageDto';
import type { SampleUsageQuery } from '@/application/model/query/SampleUsageQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const sampleUsageApi = {
  query(params: SampleUsageQuery, page: PageQuery) {
    return client.get<PageResult<SampleUsageDto>>('sampleUsage.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<SampleUsageDto>(`sampleUsage.getById?id=${id}`);
  },

  save(dto: SampleUsageDto) {
    return client.post<SampleUsageDto>('sampleUsage.save', dto);
  },

  delete(id: number) {
    return client.post(`sampleUsage.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<SampleUsageDto>(`sampleUsage.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<SampleUsageDto>(`sampleUsage.revoke?id=${id}`);
  },
};

export default sampleUsageApi;
