import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type FactoryMaterialRemainQuery from "@/application/model/query/FactoryMaterialRemainQuery.ts";
import type FactoryMaterialRemainDto from "@/application/model/dto/FactoryMaterialRemainDto.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type UpdateFactoryMaterialRemainMaterialActualCommand from "@/application/model/command/UpdateFactoryMaterialRemainMaterialActualCommand.ts";

const factoryMaterialRemainApi = {
  create(dto: FactoryMaterialRemainDto) {
    return http.post<FactoryMaterialRemainDto>('factoryMaterialRemain.create', dto)
  },

  query(params: FactoryMaterialRemainQuery, page: PageQuery) {
    return http.get<PageResult<FactoryMaterialRemainDto>>('factoryMaterialRemain.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<FactoryMaterialRemainDto>(`factoryMaterialRemain.getById?id=${id}`)
  },

  listAvailableSchedules(remainId: number) {
    return http.get<ProductionScheduleDto[]>(`factoryMaterialRemain.listAvailableSchedules?remainId=${remainId}`)
  },

  addSchedules(remainId: number, scheduleIds: number[]) {
    return http.post<FactoryMaterialRemainDto>(`factoryMaterialRemain.addSchedules?remainId=${remainId}`, scheduleIds)
  },

  removeSchedules(remainId: number, scheduleIds: number[]) {
    return http.post<FactoryMaterialRemainDto>(`factoryMaterialRemain.removeSchedules?remainId=${remainId}`, scheduleIds)
  },

  updateMaterialActual(remainId: number, command: UpdateFactoryMaterialRemainMaterialActualCommand) {
    return http.post<FactoryMaterialRemainDto>(`factoryMaterialRemain.updateMaterialActual?remainId=${remainId}`, command)
  },

  batchUpdateMaterialActual(remainId: number, commands: UpdateFactoryMaterialRemainMaterialActualCommand[]) {
    return http.post<FactoryMaterialRemainDto>(`factoryMaterialRemain.batchUpdateMaterialActual?remainId=${remainId}`, commands)
  },

  submit(remainId: number) {
    return http.post<FactoryMaterialRemainDto>(`factoryMaterialRemain.submit?remainId=${remainId}`, {})
  },

  revoke(remainId: number) {
    return http.post<FactoryMaterialRemainDto>(`factoryMaterialRemain.revoke?remainId=${remainId}`, {})
  },

  delete(id: number) {
    return http.post(`factoryMaterialRemain.delete?id=${id}`)
  },
};

export default factoryMaterialRemainApi;

