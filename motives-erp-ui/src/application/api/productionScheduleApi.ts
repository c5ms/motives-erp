import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {ProductionScheduleQuery} from "@/application/model/query/ProductionScheduleQuery";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";

const productionScheduleApi = {
  query(params: ProductionScheduleQuery, page: PageQuery) {
    return http.get<PageResult<ProductionScheduleDto>>('productionSchedule.query', {...params, ...page})
  },
};

export default productionScheduleApi;
