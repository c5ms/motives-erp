import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type { SampleUsageDto } from "@/application/model/dto/SampleUsageDto"
import type { SampleUsageQuery } from "@/application/model/query/SampleUsageQuery"
import type { SampleUsageInventoryVo } from "@/application/model/vo/SampleUsageInventoryVo"

const sampleUsageApi = {
  query(params: SampleUsageQuery, page: PageQuery) {
    return http.get<PageResult<SampleUsageDto>>("sampleUsage.query", { ...params, ...page });
  },

  getById(id: number) {
    return http.get<SampleUsageDto>(`sampleUsage.getById?id=${id}`);
  },

  save(dto: SampleUsageDto) {
    return http.post<SampleUsageDto>("sampleUsage.save", dto);
  },

  delete(id: number) {
    return http.post(`sampleUsage.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<SampleUsageDto>(`sampleUsage.submit?id=${id}`);
  },

  revoke(id: number) {
    return http.post<SampleUsageDto>(`sampleUsage.revoke?id=${id}`);
  },

  listAvailableInventory(customerId: number, styleId?: number) {
    return http.get<SampleUsageInventoryVo[]>(`sampleUsage.listAvailableInventory?customerId=${customerId}${styleId != null ? `&styleId=${styleId}` : ""}`);
  },
};

export default sampleUsageApi;
