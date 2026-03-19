import type { Stock } from './StockDto';
import type { MaterialVo } from './vo/MaterialVo';
import type { WarehouseVo } from './vo/WarehouseVo';

export interface StockTransactionDto {
  id?: number;
  /** 变动方向：入库 / 出库 */
  direction?: string;
  /** 操作类型（业务类型） */
  operation?: string;
  /** 变动数量（入库为正，出库为负） */
  changeQty?: number;
  /** 操作时间 */
  transactionTime?: string;
  /** 业务日期（业务实际发生日期，如收料日期） */
  businessDate?: string;
}
