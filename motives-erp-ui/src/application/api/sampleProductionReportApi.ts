import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type { SampleProductionReportDto } from "@/application/model/dto/SampleProductionReportDto"
import type { SampleProductionReportQuery } from "@/application/model/query/SampleProductionReportQuery.ts";

const sampleProductionReportApi = {
  query(params: SampleProductionReportQuery, page: PageQuery) {
    return http.get<PageResult<SampleProductionReportDto>>("sampleProductionReport.query", { ...params, ...page });
  },

  listByScheduleId(scheduleId: number) {
    return http.get<SampleProductionReportDto[]>("sampleProductionReport.listByScheduleId", { scheduleId });
  },

  save(dto: SampleProductionReportDto) {
    return http.post<SampleProductionReportDto>("sampleProductionReport.save", dto);
  },

  delete(id: number) {
    return http.post(`sampleProductionReport.delete?id=${id}`);
  },
};

export default sampleProductionReportApi;
