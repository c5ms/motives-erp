import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { ProductionReportQuery } from "@/application/model/query/ProductionReportQuery"
import type { ProductionReportDto } from "@/application/model/dto/ProductionReportDto"
import type { FactoryDto } from "@/application/model/dto/FactoryDto"

const productionReportApi = {
  getById(id: number) {
    return http.get<ProductionReportDto>(`productionReport.getById?id=${id}`);
  },
  query(params: ProductionReportQuery, page: PageQuery) {
    return http.get<PageResult<ProductionReportDto>>("productionReport.query", {...params, ...page});
  },
  listByBulkOrderId(bulkOrderId: number) {
    return http.get<ProductionReportDto[]>(`productionReport.listByBulkOrderId?bulkOrderId=${bulkOrderId}`);
  },
  save(dto: ProductionReportDto) {
    return http.post<ProductionReportDto>("productionReport.save", dto);
  },
  delete(id: number) {
    return http.post(`productionReport.delete?id=${id}`);
  },
  getAvailableFactories(bulkOrderId: number) {
    return http.get<FactoryDto[]>(`productionReport.getAvailableFactories?bulkOrderId=${bulkOrderId}`);
  },
};

export default productionReportApi;
