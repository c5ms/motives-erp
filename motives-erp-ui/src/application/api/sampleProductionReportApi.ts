import client from '@/framework/util/apiClient.ts';
import type { SampleProductionReportDto } from '@/application/model/dto/SampleProductionReportDto';
import type { SampleProductionReportQuery } from '@/application/model/query/SampleProductionReportQuery.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const sampleProductionReportApi = {
  query(params: SampleProductionReportQuery, page: PageQuery) {
    return client.get<PageResult<SampleProductionReportDto>>('sampleProductionReport.query', { ...params, ...page });
  },

  save(dto: SampleProductionReportDto) {
    return client.post<SampleProductionReportDto>('sampleProductionReport.save', dto);
  },

  delete(id: number) {
    return client.post(`sampleProductionReport.delete?id=${id}`);
  },
};

export default sampleProductionReportApi;
