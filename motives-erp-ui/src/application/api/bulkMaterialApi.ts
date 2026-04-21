import client from '@/framework/util/apiClient.ts';
import type { BulkMaterialDto } from '@/application/model/dto/BulkMaterialDto';

const bulkMaterialApi = {
  saveMaterials(groupId: number, materials: BulkMaterialDto[]) {
    return client.post<BulkMaterialDto[]>(`bulkMaterial.saveMaterials?groupId=${groupId}`, materials);
  },

  deleteMaterials(materialIds: number[]) {
    return client.post(`bulkMaterial.deleteMaterials`, materialIds);
  },

  confirmMaterial(materialId: number) {
    return client.post<BulkMaterialDto>(`bulkMaterial.confirmMaterial?materialId=${materialId}`);
  },

  revokeMaterial(materialId: number) {
    return client.post<BulkMaterialDto>(`bulkMaterial.revokeMaterial?materialId=${materialId}`);
  },
};

export default bulkMaterialApi;
