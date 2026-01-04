import http from "@/application/common/http.ts";
import type BulkMaterialDto from "@/application/model/dto/BulkMaterialDto.ts";

const bulkMaterialApi = {
  saveMaterials(planId: number, materials: BulkMaterialDto[]) {
    return http.post<BulkMaterialDto[]>(`bulkMaterial.saveMaterials?planId=${planId}`, materials)
  },

  deleteMaterials(materialIds: number[]) {
    return http.post(`bulkMaterial.deleteMaterials`, materialIds)
  },

  confirmMaterial(materialId: number) {
    return http.post<BulkMaterialDto>(`bulkMaterial.confirmMaterial?materialId=${materialId}`)
  },

  revokeMaterial(materialId: number) {
    return http.post<BulkMaterialDto>(`bulkMaterial.revokeMaterial?materialId=${materialId}`)
  },
};

export default bulkMaterialApi;

