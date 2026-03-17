import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';

export interface StockTransferOrderDto {
  id?: number;
  /** 调拨单编号 */
  no?: string;
  /** 调出工厂ID，创建时必填 */
  originalFactoryId?: number;
  /** 调出工厂 */
  originalFactory?: Partial<FactoryDto>;
  /** 调入工厂ID，创建时必填 */
  receiveFactoryId?: number;
  /** 调入工厂 */
  receiveFactory?: Partial<FactoryDto>;
  /** 状态：DRAFT / EFFECTIVE */
  status?: string;
  remark?: string;
  createAt?: string;
  updateAt?: string;
}
