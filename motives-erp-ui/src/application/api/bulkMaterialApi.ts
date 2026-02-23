import http from "@/application/common/http.ts";
import type { BulkMaterialDto } from "@/application/model/dto/BulkMaterialDto"

const bulkMaterialApi = {
  saveMaterials(groupId: number, materials: BulkMaterialDto[]) {
    return http.post<BulkMaterialDto[]>(`bulkMaterial.saveMaterials?groupId=${groupId}`, materials)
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

