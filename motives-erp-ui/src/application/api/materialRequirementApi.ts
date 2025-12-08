import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialRequirementDto} from "@/application/model/dto/MaterialRequirementDto";
import type {MaterialRequirementQuery} from "@/application/model/query/MaterialRequirementQuery";

const materialRequirementApi = {
  listByExecution(executionId: number) {
    return http.get<MaterialRequirementDto[]>(`materialRequirement.listByExecution?executionId=${executionId}`)
  },
  query(params: MaterialRequirementQuery, page: PageQuery) {
    return http.get<PageResult<MaterialRequirementDto>>("materialRequirement.query", {...params, ...page});
  },
  list(params: MaterialRequirementQuery, sort?: any) {
    return http.get<MaterialRequirementDto[]>("materialRequirement.list", {...params, ...sort});
  }
};

export default materialRequirementApi;

