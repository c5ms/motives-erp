import http from "@/application/common/http.ts";
import type {MaterialRequirementDto} from "@/application/model/dto/MaterialRequirementDto";

const materialRequirementApi = {
  listByExecution(executionId: number) {
    return http.get<MaterialRequirementDto[]>(`materialRequirement.listByExecution?executionId=${executionId}`)
  }
};

export default materialRequirementApi;

