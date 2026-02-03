import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type FactoryMaterialRemainQuery from "@/application/model/query/FactoryMaterialRemainQuery.ts";
import type FactoryMaterialRemainDto from "@/application/model/dto/FactoryMaterialRemainDto.ts";
import type UpdateFactoryMaterialRemainMaterialActualCommand from "@/application/model/command/UpdateFactoryMaterialRemainMaterialActualCommand.ts";

const factoryMaterialRemainApi = {
  query(params: FactoryMaterialRemainQuery, page: PageQuery) {
    return http.get<PageResult<FactoryMaterialRemainDto>>('factoryMaterialRemain.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<FactoryMaterialRemainDto>(`factoryMaterialRemain.getById?id=${id}`)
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

