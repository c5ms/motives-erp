import type { FactoryVo } from "../vo/FactoryVo";
import type { CustomerVo } from "../vo/CustomerVo";
import type { SettlementRequestOrderDto } from "./SettlementRequestOrderDto";

export interface DeliverySettlementDto {
  id?: number;
  version?: number;
  deliveryId?: number;
  deliveryNo?: string;
  deliveryOrderNo?: string;
  invoiceNos?: string[];
  destinationPort?: string;
  factory?: FactoryVo | null;
  customer?: CustomerVo | null;
  type?: string;
  contractAmount?: number | null;
  totalAmount?: number | null;
  settlementAmount?: number | null;
  otherAmount?: number | null;
  deductionAmount?: number | null;
  additionAmount?: number | null;
  paidAmount?: number | null;
  status?: string;
  currency?: string;
  paymentMethod?: string;
  otherFeeSettled?: boolean | null;
  createAt?: string;
  updateAt?: string;
  orders?: SettlementRequestOrderDto[];
}
