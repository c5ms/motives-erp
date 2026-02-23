import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type { SampleProductionScheduleDto } from "@/application/model/dto/SampleProductionScheduleDto"
import type { SampleProductionScheduleQuery } from "@/application/model/query/SampleProductionScheduleQuery.ts";
import type { SampleProductionScheduleCommand } from "@/application/model/command/SampleProductionScheduleCommand"

const sampleProductionScheduleApi = {
  getById(id: number) {
    return http.get<SampleProductionScheduleDto | null>("sampleProductionSchedule.getById", { id });
  },

  query(params: SampleProductionScheduleQuery, page: PageQuery) {
    return http.get<PageResult<SampleProductionScheduleDto>>("sampleProductionSchedule.query", { ...params, ...page });
  },

  schedule(command: SampleProductionScheduleCommand) {
    return http.post<SampleProductionScheduleDto>("sampleProductionSchedule.schedule", command);
  },

  complete(id: number) {
    return http.post<SampleProductionScheduleDto>(`sampleProductionSchedule.complete?id=${id}`);
  },
};
export default sampleProductionScheduleApi;
