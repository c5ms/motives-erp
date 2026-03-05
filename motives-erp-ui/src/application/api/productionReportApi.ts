import client from "@/framework/util/apiClient.ts";
import type { ProductionReportQuery } from "@/application/model/query/ProductionReportQuery"
import type { ProductionReportDto } from "@/application/model/dto/ProductionReportDto"
import type { FactoryDto } from "@/application/model/dto/FactoryDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const productionReportApi = {
  getById(id: number) {
    return client.get<ProductionReportDto>(`productionReport.getById?id=${id}`);
  },
  query(params: ProductionReportQuery, page: PageQuery) {
    return client.get<PageResult<ProductionReportDto>>("productionReport.query", {...params, ...page});
  },
  listByBulkOrderId(bulkOrderId: number) {
    return client.get<ProductionReportDto[]>(`productionReport.listByBulkOrderId?bulkOrderId=${bulkOrderId}`);
  },
  save(dto: ProductionReportDto) {
    return client.post<ProductionReportDto>("productionReport.save", dto);
  },
  delete(id: number) {
    return client.post(`productionReport.delete?id=${id}`);
  },
  getAvailableFactories(bulkOrderId: number) {
    return client.get<FactoryDto[]>(`productionReport.getAvailableFactories?bulkOrderId=${bulkOrderId}`);
  },
};

export default productionReportApi;
