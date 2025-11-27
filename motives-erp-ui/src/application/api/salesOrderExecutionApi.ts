import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {SalesOrder} from "@/application/api/salesOrderApi.ts";
import type {CustomerVo} from "@/application/api/customerApi.ts";

export interface SalesOrderExecutionSaveCommand {
  id?: number;
  customerId?: number;
  styleNo: string;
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
}

export default new SalesOrderExecutionApi();

