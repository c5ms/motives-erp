import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { DeliveryBookingDto } from '@/application/model/dto/DeliveryBookingDto.ts';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { ProductionSettlementFeeDto } from '@/application/model/dto/ProductionSettlementFeeDto.ts';
import type { BulkShipmentItemDto } from '@/application/model/dto/BulkShipmentItemDto.ts';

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
  /** 订单单价（来自大货订单） */
  unitPrice?: number;
  /** 出运单价 */
  shippingUnitPrice?: number;
  /** 总价（订单单价×走货数量） */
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
  /** 出运成本（美元）= 出运费用明细汇总 */
  shippingCostUsd?: number;
  /** 佣金成本1分摊（美元） */
  commissionCost1Usd?: number;
  /** 佣金成本2分摊（美元） */
  commissionCost2Usd?: number;
  /** 税金分摊（美元） */
  allocatedTaxCostUsd?: number;
  /** 其他杂费分摊（美元） */
  allocatedOtherCostUsd?: number;
  /** 总成本（美元） */
  totalCostUsd?: number;
  /** FOB金额(USD) = 物料成本 + 加工成本 + 人民币出运费用 */
  fobAmountUsd?: number;
  /** 报关单价(USD) = 成本单价 / 成本率 */
  customsUnitPrice?: number;
  /** 关税税率(%)，用户输入 */
  customsTaxRate?: number;
  /** 报关税金(USD) = 报关单价 × 税率 × 数量 */
  customsTaxAmountUsd?: number;
  /** 物料出口费用分摊(USD) */
  allocatedMaterialExportCostUsd?: number;
  /** 成本单价（美元） */
  costUnitPrice?: number;
  /** 清关单价（美元）= 成本单价 */
  clearanceUnitPrice?: number;
  /** 成本率 */
  costRate?: number;
  /** 出口单价（美元）= 成本价 / 成本率 */
  adjustedUnitPrice?: number;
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
  /** 报价GP（来自报价单） */
  quotedGp?: number;
  /** 预算GP（来自预算明细） */
  budgetGp?: number;
  /** 出货明细 */
  items?: Array<BulkShipmentItemDto>;
}
