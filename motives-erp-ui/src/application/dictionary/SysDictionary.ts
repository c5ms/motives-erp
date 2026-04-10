import {Dictionary} from "@/framework/util/Dictionary.ts";
import BizDictStatus from "@/application/model/enums/BizDictStatus.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import CompanyStatus from "@/application/model/enums/CompanyStatus.ts";
import ClauseStatus from "@/application/model/enums/ClauseStatus.ts";
import BulkQuotationStatus from "@/application/model/enums/BulkQuotationStatus.ts";
import BulkOrderStatus from "@/application/model/enums/BulkOrderStatus.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import MaterialStatus from "@/application/model/enums/MaterialStatus.ts";
import SupplierType from "@/application/model/enums/SupplierType.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import BulkBomStatus from "@/application/model/enums/BulkBomStatus.ts";
import VasBomStatus from "@/application/model/enums/VasBomStatus.ts";
import BulkMaterialStatus from "@/application/model/enums/BulkMaterialStatus.ts";
import VasBomItemStatus from "@/application/model/enums/VasBomItemStatus.ts";
import CompleteStatus from "@/application/model/enums/CompleteStatus.ts";
import BulkMaterialAcquireType from "@/application/model/enums/BulkMaterialAcquireType.ts";
import BulkMaterialProgress from "@/application/model/enums/BulkMaterialProgress.ts";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import BulkShipmentStatus from "@/application/model/enums/BulkShipmentStatus.ts";
import BulkShipmentDeliveryStatus from "@/application/model/enums/BulkShipmentDeliveryStatus.ts";
import BulkShipmentMaterialRemainStatus from "@/application/model/enums/BulkShipmentMaterialRemainStatus.ts";
import DeliveryBookingStatus from "@/application/model/enums/DeliveryBookingStatus.ts";
import DeliveryRequestStatus from "@/application/model/enums/DeliveryRequestStatus.ts";
import CusExpRequestStatus from "@/application/model/enums/CusExpRequestStatus.ts";
import CusExpDecStatus from "@/application/model/enums/CusExpDecStatus.ts";
import DeliveryType from "@/application/model/enums/DeliveryType.ts";
import DeliveryTradeMode from "@/application/model/enums/DeliveryTradeMode.ts";
import FeeAllocationMethod from "@/application/model/enums/FeeAllocationMethod.ts";
import PartnerType from "@/application/model/enums/PartnerType.ts";
import MaterialPurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";
import SettlementStatus from "@/application/model/enums/SettlementStatus.ts";
import MaterialPurchaseScheduleStatus from "@/application/model/enums/MaterialPurchaseScheduleStatus.ts";
import MaterialTransferScheduleStatus from "@/application/model/enums/MaterialTransferScheduleStatus.ts";
import PurchaseShipmentProgress from "@/application/model/enums/PurchaseShipmentProgress.ts";
import PurchaseShipmentDestination from "@/application/model/enums/PurchaseShipmentDestination.ts";
import MaterialPurchaseOrderStatus from "@/application/model/enums/MaterialPurchaseOrderStatus.ts";
import MaterialSampleOrderStatus from "@/application/model/enums/MaterialSampleOrderStatus.ts";
import MaterialDevOrderStatus from "@/application/model/enums/MaterialDevOrderStatus.ts";
import SettlementMethod from "@/application/model/enums/SettlementMethod.ts";
import InvoiceType from "@/application/model/enums/InvoiceType.ts";
import MaterialPurchasePurpose from "@/application/model/enums/MaterialPurchasePurpose.ts";
import MaterialPurchaseReceiptStatus from "@/application/model/enums/MaterialPurchaseReceiptStatus.ts";
import MaterialRegisterOrderStatus from "@/application/model/enums/MaterialRegisterOrderStatus.ts";
import MaterialNature from "@/application/model/enums/MaterialNature.ts";
import BulkBudgetStatus from "@/application/model/enums/BulkBudgetStatus.ts";
import BulkTechnicStatus from "@/application/model/enums/BulkTechnicStatus.ts";
import TransportType from "@/application/model/enums/TransportType.ts";
import ProductionMaterialReturnStatus from "@/application/model/enums/ProductionMaterialReturnStatus.ts";
import WarehouseType from "@/application/model/enums/WarehouseType.ts";
import StockCollateOrderStatus from "@/application/model/enums/StockCollateOrderStatus.ts";
import StockStatus from "@/application/model/enums/StockStatus.ts";
import StockType from "@/application/model/enums/StockType.ts";
import MaterialStockType from "@/application/model/enums/MaterialStockType.ts";
import StockTransactionType from "@/application/model/enums/StockTransactionType.ts";
import StockTransactionBiz from "@/application/model/enums/StockTransactionBiz.ts";
import StockTransferOrderStatus from "@/application/model/enums/StockTransferOrderStatus.ts";
import StyleStatus from "@/application/model/enums/StyleStatus.ts";
import SampleOrderStatus from "@/application/model/enums/SampleOrderStatus.ts";
import SampleOrderType from "@/application/model/enums/SampleOrderType.ts";
import SampleOrderResult from "@/application/model/enums/SampleOrderResult.ts";
import SampleOrderReceiptStatus from "@/application/model/enums/SampleOrderReceiptStatus.ts";
import SampleOrderDeliveryStatus from "@/application/model/enums/SampleOrderDeliveryStatus.ts";
import SampleProductionScheduleStatus from "@/application/model/enums/SampleProductionScheduleStatus.ts";
import SampleUsageStatus from "@/application/model/enums/SampleUsageStatus.ts";
import SampleUsagePurpose from "@/application/model/enums/SampleUsagePurpose.ts";
import ProductionScheduleStatus from "@/application/model/enums/ProductionScheduleStatus.ts";
import LogisticsBillRequestFeeType from "@/application/model/enums/LogisticsBillRequestFeeType.ts";
import LogisticsBillRequestPayeeType from "@/application/model/enums/LogisticsBillRequestPayeeType.ts";
import LogisticsBillRequestStatus from "@/application/model/enums/LogisticsBillRequestStatus.ts";
import LogisticsBillRequestItemStatus from "@/application/model/enums/LogisticsBillRequestItemStatus.ts";
import LogisticsBillPaymentStatus from "@/application/model/enums/LogisticsBillPaymentStatus.ts";
import ProductionTransferMode from "@/application/model/enums/ProductionTransferMode.ts";
import ProductionTransferStatus from "@/application/model/enums/ProductionTransferStatus.ts";
import BillFeeStatus from "@/application/model/enums/BillFeeStatus.ts";
import InvoiceStatus from "@/application/model/enums/InvoiceStatus.ts";
import BillFeePayerType from "@/application/model/enums/BillFeePayerType.ts";
import BillFeePayeeType from "@/application/model/enums/BillFeePayeeType.ts";
import InvoiceMatchRequestStatus from "@/application/model/enums/InvoiceMatchRequestStatus.ts";
import MaterialPurchaseSettlementStatus from "@/application/model/enums/MaterialPurchaseSettlementStatus.ts";
import MaterialPurchaseReceiptInvoiceStatus from "@/application/model/enums/MaterialPurchaseReceiptInvoiceStatus.ts";
import BulkShipmentCostStatus from "@/application/model/enums/BulkShipmentCostStatus.ts";
import ProductionSettlementStatus from "@/application/model/enums/ProductionSettlementStatus.ts";
import DeliveryBookingSettlementStatus from "@/application/model/enums/DeliveryBookingSettlementStatus.ts";
import PaymentRequestStatus from "@/application/model/enums/PaymentRequestStatus.ts";
import PaymentRequestBiz from "@/application/model/enums/PaymentRequestBiz.ts";
import DeclarationElementType from "@/application/model/enums/DeclarationElementType.ts";
import MaterialTestType from "@/application/model/enums/MaterialTestType.ts";
import MaterialTestCategory from "@/application/model/enums/MaterialTestCategory.ts";
import MaterialTestNature from "@/application/model/enums/MaterialTestNature.ts";
import FeeBearer from "@/application/model/enums/FeeBearer.ts";
import MaterialTestRequestStatus from "@/application/model/enums/MaterialTestRequestStatus.ts";

export default {
  MaterialStockType: Dictionary.fromObject(MaterialStockType),
  BizDictStatus: Dictionary.fromObject(BizDictStatus),
  CompleteStatus: Dictionary.fromObject(CompleteStatus),
  BulkOrderStatus: Dictionary.fromObject(BulkOrderStatus),
  SupplierType: Dictionary.fromObject(SupplierType),
  PartnerStatus: Dictionary.fromObject(PartnerStatus),
  CompanyStatus: Dictionary.fromObject(CompanyStatus),
  ClauseType: Dictionary.fromObject(ClauseType),
  ClauseStatus: Dictionary.fromObject(ClauseStatus),
  BulkQuotationStatus: Dictionary.fromObject(BulkQuotationStatus),
  BulkBomStatus: Dictionary.fromObject(BulkBomStatus),
  VasBomStatus: Dictionary.fromObject(VasBomStatus),
  MaterialCategory: Dictionary.fromObject(MaterialCategory),
  MaterialNature: Dictionary.fromObject(MaterialNature),
  MaterialPurchasePurpose: Dictionary.fromObject(MaterialPurchasePurpose),
  MaterialPurchaseScheduleStatus: Dictionary.fromObject(MaterialPurchaseScheduleStatus),
  MaterialTransferScheduleStatus: Dictionary.fromObject(MaterialTransferScheduleStatus),
  MaterialStatus: Dictionary.fromObject(MaterialStatus),
  BulkMaterialStatus: Dictionary.fromObject(BulkMaterialStatus),
  VasBomItemStatus: Dictionary.fromObject(VasBomItemStatus),
  BulkMaterialAcquireType: Dictionary.fromObject(BulkMaterialAcquireType),
  BulkMaterialProgress: Dictionary.fromObject(BulkMaterialProgress),
  ProductionContractStatus: Dictionary.fromObject(ProductionContractStatus),
  BulkShipmentStatus: Dictionary.fromObject(BulkShipmentStatus),
  BulkShipmentDeliveryStatus: Dictionary.fromObject(BulkShipmentDeliveryStatus),
  BulkShipmentMaterialRemainStatus: Dictionary.fromObject(BulkShipmentMaterialRemainStatus),
  DeliveryBookingStatus: Dictionary.fromObject(DeliveryBookingStatus),
  DeliveryRequestStatus: Dictionary.fromObject(DeliveryRequestStatus),
  CusExpRequestStatus: Dictionary.fromObject(CusExpRequestStatus),
  CusExpDecStatus: Dictionary.fromObject(CusExpDecStatus),
  DeliveryType: Dictionary.fromObject(DeliveryType),
  DeliveryTradeMode: Dictionary.fromObject(DeliveryTradeMode),
  FeeAllocationMethod: Dictionary.fromObject(FeeAllocationMethod),
  PartnerType: Dictionary.fromObject(PartnerType),
  MaterialPurchaseContractStatus: Dictionary.fromObject(MaterialPurchaseContractStatus),
  SettlementStatus: Dictionary.fromObject(SettlementStatus),
  PurchaseShipmentProgress: Dictionary.fromObject(PurchaseShipmentProgress),
  PurchaseShipmentDestination: Dictionary.fromObject(PurchaseShipmentDestination),
  MaterialPurchaseOrderStatus: Dictionary.fromObject(MaterialPurchaseOrderStatus),
  MaterialSampleOrderStatus: Dictionary.fromObject(MaterialSampleOrderStatus),
  MaterialDevOrderStatus: Dictionary.fromObject(MaterialDevOrderStatus),
  SettlementMethod: Dictionary.fromObject(SettlementMethod),
  InvoiceType: Dictionary.fromObject(InvoiceType),
  MaterialPurchaseReceiptStatus: Dictionary.fromObject(MaterialPurchaseReceiptStatus),
  MaterialRegisterOrderStatus: Dictionary.fromObject(MaterialRegisterOrderStatus),
  BulkBudgetStatus: Dictionary.fromObject(BulkBudgetStatus),
  BulkTechnicStatus: Dictionary.fromObject(BulkTechnicStatus),
  TransportType: Dictionary.fromObject(TransportType),
  ProductionMaterialReturnStatus: Dictionary.fromObject(ProductionMaterialReturnStatus),
  WarehouseType: Dictionary.fromObject(WarehouseType),
  StockCollateOrderStatus: Dictionary.fromObject(StockCollateOrderStatus),
  StockStatus: Dictionary.fromObject(StockStatus),
  StockType: Dictionary.fromObject(StockType),
  StockTransactionType: Dictionary.fromObject(StockTransactionType),
  StockTransactionBiz: Dictionary.fromObject(StockTransactionBiz),
  StockTransferOrderStatus: Dictionary.fromObject(StockTransferOrderStatus),
  StyleStatus: Dictionary.fromObject(StyleStatus),
  SampleOrderStatus: Dictionary.fromObject(SampleOrderStatus),
  SampleOrderType: Dictionary.fromObject(SampleOrderType),
  SampleOrderResult: Dictionary.fromObject(SampleOrderResult),
  SampleOrderReceiptStatus: Dictionary.fromObject(SampleOrderReceiptStatus),
  SampleOrderDeliveryStatus: Dictionary.fromObject(SampleOrderDeliveryStatus),
  SampleProductionScheduleStatus: Dictionary.fromObject(SampleProductionScheduleStatus),
  SampleUsageStatus: Dictionary.fromObject(SampleUsageStatus),
  SampleUsagePurpose: Dictionary.fromObject(SampleUsagePurpose),
  ProductionScheduleStatus: Dictionary.fromObject(ProductionScheduleStatus),
  LogisticsBillRequestFeeType: Dictionary.fromObject(LogisticsBillRequestFeeType),
  LogisticsBillRequestPayeeType: Dictionary.fromObject(LogisticsBillRequestPayeeType),
  LogisticsBillRequestStatus: Dictionary.fromObject(LogisticsBillRequestStatus),
  LogisticsBillRequestItemStatus: Dictionary.fromObject(LogisticsBillRequestItemStatus),
  LogisticsBillPaymentStatus: Dictionary.fromObject(LogisticsBillPaymentStatus),
  BillFeeStatus: Dictionary.fromObject(BillFeeStatus),
  InvoiceStatus: Dictionary.fromObject(InvoiceStatus),
  BillFeePayerType: Dictionary.fromObject(BillFeePayerType),
  BillFeePayeeType: Dictionary.fromObject(BillFeePayeeType),
  ProductionTransferMode: Dictionary.fromObject(ProductionTransferMode),
  ProductionTransferStatus: Dictionary.fromObject(ProductionTransferStatus),
  InvoiceMatchRequestStatus: Dictionary.fromObject(InvoiceMatchRequestStatus),
  MaterialPurchaseSettlementStatus: Dictionary.fromObject(MaterialPurchaseSettlementStatus),
  MaterialPurchaseReceiptInvoiceStatus: Dictionary.fromObject(MaterialPurchaseReceiptInvoiceStatus),
  BulkShipmentCostStatus: Dictionary.fromObject(BulkShipmentCostStatus),
  PaymentRequestStatus: Dictionary.fromObject(PaymentRequestStatus),
  PaymentRequestBiz: Dictionary.fromObject(PaymentRequestBiz),
  ProductionSettlementStatus: Dictionary.fromObject(ProductionSettlementStatus),
  DeliveryBookingSettlementStatus: Dictionary.fromObject(DeliveryBookingSettlementStatus),
  DeclarationElementType: Dictionary.fromObject(DeclarationElementType),
  MaterialTestType: Dictionary.fromObject(MaterialTestType),
  MaterialTestCategory: Dictionary.fromObject(MaterialTestCategory),
  MaterialTestNature: Dictionary.fromObject(MaterialTestNature),
  FeeBearer: Dictionary.fromObject(FeeBearer),
  MaterialTestRequestStatus: Dictionary.fromObject(MaterialTestRequestStatus),
};
