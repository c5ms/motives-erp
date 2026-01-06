import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialScheduleQuery} from "@/application/model/query/MaterialScheduleQuery";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto";

const materialScheduleApi = {
  query(params: MaterialScheduleQuery, page: PageQuery) {
    return http.get<PageResult<MaterialScheduleDto>>('materialScheduleV2.query', {...params, ...page})
  },
  listByPlanId(planId: number) {
    return http.get<MaterialScheduleDto[]>(`materialScheduleV2.listByPlanId?planId=${planId}`);
  },
  saveSchedule(planId: number, schedule: MaterialScheduleDto) {
    return http.post<MaterialScheduleDto>(`materialScheduleV2.saveSchedule?planId=${planId}`, schedule);
  },
  deleteSchedule(id: number) {
    return http.post(`materialScheduleV2.deleteSchedule?id=${id}`);
  },
  batchSaveSchedules(schedules: MaterialScheduleDto[]) {
    return http.post<MaterialScheduleDto[]>("materialScheduleV2.batchSaveSchedules", schedules);
  }
};

export default materialScheduleApi;
