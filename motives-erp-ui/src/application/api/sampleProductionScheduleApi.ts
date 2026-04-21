import client from '@/framework/util/apiClient.ts';
import type { SampleProductionScheduleDto } from '@/application/model/dto/SampleProductionScheduleDto';
import type { SampleProductionScheduleQuery } from '@/application/model/query/SampleProductionScheduleQuery.ts';
import type { SampleProductionScheduleCommand } from '@/application/model/command/SampleProductionScheduleCommand';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const sampleProductionScheduleApi = {
  getById(id: number) {
    return client.get<SampleProductionScheduleDto | null>('sampleProductionSchedule.getById', { id });
  },

  query(params: SampleProductionScheduleQuery, page: PageQuery) {
    return client.get<PageResult<SampleProductionScheduleDto>>('sampleProductionSchedule.query', { ...params, ...page });
  },

  schedule(command: SampleProductionScheduleCommand) {
    return client.post<SampleProductionScheduleDto>('sampleProductionSchedule.schedule', command);
  },

  complete(id: number) {
    return client.post<SampleProductionScheduleDto>(`sampleProductionSchedule.complete?id=${id}`);
  },
};
export default sampleProductionScheduleApi;
