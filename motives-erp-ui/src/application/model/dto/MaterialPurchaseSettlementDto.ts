import type { MaterialPurchaseReceiptVo } from "./MaterialPurchaseReceiptVo";
import type { MaterialPurchaseContractVo } from "./MaterialPurchaseContractVo";
import type { SupplierVo } from "./SupplierVo";
import type { MaterialPurchaseReceiptItemDto } from "./MaterialPurchaseReceiptItemDto";
import type { MaterialPurchaseContractFeeDto } from "./MaterialPurchaseContractFeeDto";
import type { MaterialPurchaseSettlementFeeDto } from "./MaterialPurchaseSettlementFeeDto";
import type { OrderNo } from "../common/OrderNo";

export interface SettlementReceiptGroupDto {
  receipt: MaterialPurchaseReceiptVo;
  items: MaterialPurchaseReceiptItemDto[];
  totalSettledAmount: number;
}

export interface MaterialPurchaseSettlementDto {
  id: number;
  version: number;
  createAt: string;
  updateAt: string;
  no: OrderNo;
  receipts: MaterialPurchaseReceiptVo[];
  receiptGroups: SettlementReceiptGroupDto[];
  supplierId: number;
  supplier: SupplierVo;
  contractId: number;
  contract: MaterialPurchaseContractVo;
  status: string;
  totalSettledAmount: number;
  totalContractFeeAmount: number;
  totalSettlementFeeAmount: number;
  totalAmount: number;
  /** 保存抵扣后落库的按结算单分摊抵扣额 */
  allocatedAdvanceOffsetAmount?: number;
  /** 付款申请详情中按合同抵扣分摊后的应付 */
  netPayableAfterAdvanceOffset?: number;
  contractFeeIds: number[];
  settlementFees: MaterialPurchaseSettlementFeeDto[];
  contractFees: MaterialPurchaseContractFeeDto[];
  remark: string;
  invoiceRemark: string;
  settlementDate: string;
  settler: string;
  items: MaterialPurchaseReceiptItemDto[];
  isPaid?: boolean;
  $action?: {
    edit: boolean;
    submit: boolean;
    delete: boolean;
    revoke: boolean;
  };
}