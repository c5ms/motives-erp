import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {SalesOrder} from "@/application/api/salesOrderApi.ts";
import type {CustomerVo} from "@/application/api/customerApi.ts";

export interface SalesOrderExecutionSaveCommand {
  id?: number;
  customerId?: number;
  styleNo?: string;
  name?: string;
  remark?: string;
}

export interface SalesOrderExecutionQuery {
  customerId?: number;
  styleNo?: string;
  name?: string;
  status?: string;
}



export interface SalesOrderExecution {
  id?: number;
  version?: number;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  name?: string;
  status?: string;
  remark?: string;
  sizes?: string[];
  colors?: string[];
  fabrics?: SalesOrderMaterial[];
  accessories?: SalesOrderMaterial[];
}

export interface MaterialVo {
  id?: number;
  name?: string;
  subcategory?: string;
  unit?: string;
}

export interface SalesOrderMaterial {
  id?: number;
  version?: number;
  category?: string;
  part?: string;
  subcategory?: string;
  materialId?: number;
  material?: MaterialVo;
  specification?: string;
  composition?: string;
  width?: string;
  gramWeight?: number;
  unit?: string;
  acquireType?: string;
  orderId?: number;
  budgetPrice?: number;
  isOverBudget?: boolean;
  remark?: string;
  progress?: string;
  status?: string;
  consumption?: number;
  isColorSeparated?: boolean;
  isSizeSeparated?: boolean;
  isConsumptionSeparated?: boolean;
  lossRate?: number;
  demandQty?: number;
  sortNum?: number;
  colors?: any[];
  sizes?: any[];
  consumptions?: any[];
}

class SalesOrderExecutionApi {

  query(params: SalesOrderExecutionQuery, page: PageQuery) {
    return http.get<PageResult<SalesOrderExecution>>('salesOrderExecution.query', {...params, ...page})
  }

  getById(id: number) {
    return http.get<SalesOrderExecution>(`salesOrderExecution.getById?id=${id}`)
  }

  save(command: SalesOrderExecutionSaveCommand) {
    return http.post<SalesOrderExecution>('salesOrderExecution.save', command)
  }

  delete(id: number) {
    return http.post(`salesOrderExecution.delete?id=${id}`)
  }

  addOrders(executionId: number, orderIds: number[]) {
    return http.post<SalesOrderExecution>(`salesOrderExecution.addOrders?executionId=${executionId}`, orderIds)
  }

  removeOrders(executionId: number, orderIds: number[]) {
    return http.post<SalesOrderExecution>(`salesOrderExecution.removeOrders?executionId=${executionId}`, orderIds)
  }

  listAvailableOrders(executionId: number) {
    return http.get<SalesOrder[]>(`salesOrderExecution.listAvailableOrders?executionId=${executionId}`)
  }

  listBoundOrders(executionId: number) {
    return http.get<SalesOrder[]>(`salesOrderExecution.listBoundOrders?executionId=${executionId}`)
  }

  submit(id: number) {
    return http.post<SalesOrderExecution>(`salesOrderExecution.submit?id=${id}`)
  }

  saveMaterials(executionId: number, materials: SalesOrderMaterial[]) {
    return http.post<SalesOrderMaterial[]>(`salesOrderExecution.saveMaterials?executionId=${executionId}`, materials)
  }

  deleteMaterials(executionId: number, materialIds: number[]) {
    return http.post(`salesOrderExecution.deleteMaterials?executionId=${executionId}`, materialIds)
  }
}

export default new SalesOrderExecutionApi();

