import http from "@/application/common/http.ts";
import type { MaterialPurchaseHistoryDto } from "@/application/model/dto/MaterialPurchaseHistoryDto";

const materialPurchaseHistoryApi = {
  queryBySupplierMaterial(supplierMaterialId: number) {
    return http.get<MaterialPurchaseHistoryDto[]>('materialPurchaseHistory.queryBySupplierMaterial', {supplierMaterialId})
  }
};

export default materialPurchaseHistoryApi;
