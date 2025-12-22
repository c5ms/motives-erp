import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type MaterialPurchaseHistoryQuery from "@/application/model/query/MaterialPurchaseHistoryQuery";
import type MaterialPurchaseHistoryDto from "@/application/model/dto/MaterialPurchaseHistoryDto";

const materialPurchaseHistoryApi = {
  query(params: MaterialPurchaseHistoryQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPurchaseHistoryDto>>('materialPurchaseHistory.query', {...params, ...page})
  },
  queryBySupplierMaterial(supplierMaterialId: number) {
    return http.get<MaterialPurchaseHistoryDto[]>('materialPurchaseHistory.queryBySupplierMaterial', {supplierMaterialId})
  }
};

export default materialPurchaseHistoryApi;
