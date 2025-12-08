import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {PurchaseOrderDto} from "@/application/model/dto/PurchaseOrderDto";
import type {PurchaseOrderQuery} from "@/application/model/query/PurchaseOrderQuery";
import type {MaterialRequirementDto} from "@/application/model/dto/MaterialRequirementDto";
import type {SalesOrderMaterialDto} from "@/application/model/dto/SalesOrderMaterialDto";

const purchaseOrderApi = {
  query(params: PurchaseOrderQuery, page: PageQuery) {
    return http.get<PageResult<PurchaseOrderDto>>("purchaseOrder.query", {...params, ...page});
  },
  getById(id: number) {
    return http.get<PurchaseOrderDto>(`purchaseOrder.getById?id=${id}`);
  },
  save(dto: PurchaseOrderDto) {
    return http.post<PurchaseOrderDto>("purchaseOrder.save", dto);
  },
  addRequirements(purchaseOrderId: number, requirementIds: number[]) {
    return http.post<PurchaseOrderDto>(`purchaseOrder.addRequirements?purchaseOrderId=${purchaseOrderId}`, requirementIds);
  },
  removeRequirements(purchaseOrderId: number, requirementIds: number[]) {
    return http.post<PurchaseOrderDto>(`purchaseOrder.removeRequirements?purchaseOrderId=${purchaseOrderId}`, requirementIds);
  },
  delete(id: number) {
    return http.post(`purchaseOrder.delete?id=${id}`);
  },
  submit(id: number) {
    return http.post<PurchaseOrderDto>(`purchaseOrder.submit?id=${id}`);
  },
  listAvailableRequirements(purchaseOrderId: number) {
    return http.get<MaterialRequirementDto[]>(`purchaseOrder.listAvailableRequirements?purchaseOrderId=${purchaseOrderId}`);
  },
  listPurchasableMaterials(purchaseOrderId: number) {
    return http.get<SalesOrderMaterialDto[]>(`purchaseOrder.listPurchasableMaterials?purchaseOrderId=${purchaseOrderId}`);
  },
  addItems(purchaseOrderId: number, salesOrderMaterialIds: number[]) {
    return http.post<PurchaseOrderDto>(`purchaseOrder.addItems?purchaseOrderId=${purchaseOrderId}`, salesOrderMaterialIds);
  }
};

export default purchaseOrderApi;
