import client from '@/framework/util/apiClient.ts';
import type { ProductionScheduleQuery } from '@/application/model/query/ProductionScheduleQuery';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const productionScheduleApi = {
  query(params: ProductionScheduleQuery, page: PageQuery) {
    return client.get<PageResult<ProductionScheduleDto>>('productionSchedule.query', { ...params, ...page });
  },

  saveSchedule(dto: ProductionScheduleDto) {
    return client.post<ProductionScheduleDto>('productionSchedule.saveSchedule', dto);
  },

  getById(id: number) {
    return client.get<ProductionScheduleDto>(`productionSchedule.getById?id=${id}`);
  },
  updateScheduleProductionInfo(id: number, command: UpdateScheduleProductionInfoCommand) {
    return client.post<ProductionScheduleDto>(`productionSchedule.updateScheduleProductionInfo?id=${id}`, command);
  },
  cancelSchedule(id: number) {
    return client.post<ProductionScheduleDto>(`productionSchedule.cancelSchedule?id=${id}`);
  },

  listByBulkOrderId(bulkOrderId: number) {
    return client.get<ProductionScheduleDto[]>(`productionSchedule.listByBulkOrderId?bulkOrderId=${bulkOrderId}`);
  },

  listMaterialRequests(scheduleId: number) {
    return client.get<ProductionMaterialRequestDto[]>(`productionSchedule.listMaterialRequests?scheduleId=${scheduleId}`);
  },

  /**
   * 创建空白排产（拆分快捷入口）
   * 仅 DRAFT 状态可拆分
   * 创建空白排产，用户后续通过编辑按钮填写排产信息
   */
  createEmptySchedule(scheduleId: number) {
    return client.post<ProductionScheduleDto>(`productionSchedule.createEmptySchedule?id=${scheduleId}`);
  },

  /**
   * 提交排产
   * 将排产状态从 DRAFT 变为 EFFECTIVE
   * 提交后禁止拆分（必须走调厂流程）
   */
  submit(scheduleId: number) {
    return client.post<ProductionScheduleDto>(`productionSchedule.submit?id=${scheduleId}`);
  },

  /**
   * 删除排产
   * 仅 DRAFT 或 EFFECTIVE 状态可删除
   * 禁止删除订单的最后一个排产
   */
  deleteSchedule(scheduleId: number) {
    return client.post<void>(`productionSchedule.deleteSchedule?id=${scheduleId}`);
  },
};

export interface UpdateScheduleProductionInfoCommand {
  actualCuttingDate?: string;
  materialReadyDate?: string;
  materialReleaseDate?: string;
  productionStartDate?: string;
  firstWeekCapacity?: number;
  secondWeekCapacity?: number;
}

export default productionScheduleApi;
