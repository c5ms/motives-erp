import http from "@/application/common/http.ts";
import type MaterialTransferDto from "@/application/model/dto/MaterialTransferDto";

const materialTransferApi = {
  listByPlanId(planId: number) {
    return http.get<MaterialTransferDto[]>(`materialTransfer.listByPlanId?planId=${planId}`);
  },
  saveTransfer(planId: number, transfer: MaterialTransferDto) {
    return http.post<MaterialTransferDto>(`materialTransfer.saveTransfer?planId=${planId}`, transfer);
  },
  deleteTransfer(id: number) {
    return http.post(`materialTransfer.deleteTransfer?id=${id}`);
  },
};

export default materialTransferApi;
