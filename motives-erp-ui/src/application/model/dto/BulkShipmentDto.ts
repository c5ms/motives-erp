import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CusExpDecDto } from '@/application/model/dto/CusExpDecDto.ts';
import type { CusExpRequestDto } from '@/application/model/dto/CusExpRequestDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { DeliveryBookingDto } from '@/application/model/dto/DeliveryBookingDto.ts';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { ProductionSettlementFeeDto } from '@/application/model/dto/ProductionSettlementFeeDto.ts';

export interface BulkShipmentDto {
  id?: number;
  /** 出货单号 */
  no?: string;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  outboundFactoryId?: number;
  outboundFactory?: Partial<FactoryDto>;
  takingFactoryId?: number;
  takingFactory?: Partial<FactoryDto>;
  emlFactoryId?: number;
  emlFactory?: Partial<FactoryDto>;
  invoiceNo?: string;
  shipDate?: string;
  paymentMethod?: string;
  transportType?: string;
  incoterms?: string;
  brand?: string;
  inlandOrigin?: string;
  /** 往来账户（公司抬头/卖方） */
  company?: Partial<CompanyDto>;
  productionScheduleId?: number;
  deliveryRequestId?: number;
  deliveryRequest?: Partial<DeliveryRequestDto>;
  deliveryBookingId?: number;
  deliveryBooking?: Partial<DeliveryBookingDto>;
  cusExpRequestId?: number;
  cusExpRequest?: Partial<CusExpRequestDto>;
  cusExpDecId?: number;
  cusExpDec?: Partial<CusExpDecDto>;
  deliveryOrderId?: number;
  productionSchedule?: Partial<ProductionScheduleDto>;
  shipQuantity?: number;
  stockedQuantity?: number;
  grossWeight?: number;
  netWeight?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  hangingMethod?: string;
  cartonType?: string;
  cartonQuantity?: number;
  totalAmount?: number;
  packing?: string;
  remark?: string;
  status?: string;
  isFinal?: boolean;
  cusExpRequestNo?: string;
  emlHeadId?: number;
  emlHead?: Partial<SasNptsEmlHeadDto>;
  emlItemNo?: number;
  /** 项号（订舱导出排序/合并） */
  itemNo?: number;
  /** 是否已做成本 */
  isCost?: boolean;
  /** 成本单ID */
  costId?: number;
  /** 成本单编号 */
  costNo?: string;
  /** 成本单状态 */
  costStatus?: string;
  /** 物料成本（美元） */
  materialCostUsd?: number;
  /** 加工成本（原币） */
  processingCost?: number;
  /** 加工成本（美元） */
  processingCostUsd?: number;
  /** 运输成本 */
  shippingCost?: number;
  /** 总成本（美元） */
  totalCostUsd?: number;
  currency?: string;
  /** 是否已完成加工费结算 */
  isSettled?: boolean;
  settlementId?: number;
  settledQty?: number;
  settledUnitPrice?: number;
  settledAmount?: number;
  totalFeeAmount?: number;
  invoiceUnitPrice?: number;
  settlementRemark?: string;
  /** 往来账户（结算时从结算单继承） */
  settlementCompany?: Partial<CompanyDto>;
  /** 收款工厂（结算时从结算单继承） */
  paymentFactory?: Partial<FactoryDto>;
  fees?: ProductionSettlementFeeDto[];
}
