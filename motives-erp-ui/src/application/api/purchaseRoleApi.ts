import client from "@/framework/util/apiClient.ts";
import type { PurchaseRoleDto } from "@/application/model/dto/PurchaseRoleDto.ts";
import type { PurchaseRoleQuery } from "@/application/model/query/PurchaseRoleQuery.ts";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";

export default {
  list() {
    return client.get<PurchaseRoleDto[]>("purchaseRole.list");
  },
  getById(id: number) {
    return client.get<PurchaseRoleDto>(`purchaseRole.getById?id=${id}`);
  },
  query(params: PurchaseRoleQuery, page: PageQuery) {
    return client.get<PageResult<PurchaseRoleDto>>("purchaseRole.query", { ...params, ...page });
  },
  save(dto: PurchaseRoleDto) {
    return client.post<PurchaseRoleDto>("purchaseRole.save", dto);
  },
  enable(id: number) {
    return client.post<PurchaseRoleDto>(`purchaseRole.enable?id=${id}`);
  },
  disable(id: number) {
    return client.post<PurchaseRoleDto>(`purchaseRole.disable?id=${id}`);
  },
  disableWithReplacement(id: number, replacementRoleId: number) {
    return client.post<PurchaseRoleDto>(`purchaseRole.disableWithReplacement?id=${id}&replacementRoleId=${replacementRoleId}`);
  },
  countMaterials(purchaseRoleId: number) {
    return client.get<number>(`purchaseRole.countMaterials?purchaseRoleId=${purchaseRoleId}`);
  },
  delete(id: number) {
    return client.post(`purchaseRole.delete?id=${id}`);
  },
};
