import { Dictionary } from '@/framework/util/Dictionary.ts';
import BizDictStatus from '@/application/model/enums/BizDictStatus.ts';
import PartnerStatus from '@/application/model/enums/PartnerStatus.ts';
import CompanyStatus from '@/application/model/enums/CompanyStatus.ts';
import ClauseStatus from '@/application/model/enums/ClauseStatus.ts';
import BulkQuotationStatus from '@/application/model/enums/BulkQuotationStatus.ts';
import BulkOrderStatus from '@/application/model/enums/BulkOrderStatus.ts';
import MaterialCategory from '@/application/model/enums/MaterialCategory.ts';
import MaterialStatus from '@/application/model/enums/MaterialStatus.ts';
import SupplierType from '@/application/model/enums/SupplierType.ts';
import ClauseType from '@/application/model/enums/ClauseType.ts';
import BulkBomStatus from '@/application/model/enums/BulkBomStatus.ts';
import VasBomStatus from '@/application/model/enums/VasBomStatus.ts';
import BulkMaterialStatus from '@/application/model/enums/BulkMaterialStatus.ts';
import VasBomItemStatus from '@/application/model/enums/VasBomItemStatus.ts';
import CompleteStatus from '@/application/model/enums/CompleteStatus.ts';
import BulkMaterialAcquireType from '@/application/model/enums/BulkMaterialAcquireType.ts';
import BulkMaterialProgress from '@/application/model/enums/BulkMaterialProgress.ts';
import ProductionContractStatus from '@/application/model/enums/ProductionContractStatus.ts';
import BulkShipmentStatus from '@/application/model/enums/BulkShipmentStatus.ts';
import BulkShipmentMaterialRemainStatus from '@/application/model/enums/BulkShipmentMaterialRemainStatus.ts';
import DeliveryBookingStatus from '@/application/model/enums/DeliveryBookingStatus.ts';
import DeliveryRequestStatus from '@/application/model/enums/DeliveryRequestStatus.ts';
import DeliveryType from '@/application/model/enums/DeliveryType.ts';
import DeliveryTradeMode from '@/application/model/enums/DeliveryTradeMode.ts';
import FeeAllocationMethod from '@/application/model/enums/FeeAllocationMethod.ts';
import PartnerType from '@/application/model/enums/PartnerType.ts';
import PurchaseOrderStatus from '@/application/model/enums/PurchaseOrderStatus.ts';
import SettlementStatus from '@/application/model/enums/SettlementStatus.ts';
import PurchaseScheduleStatus from '@/application/model/enums/PurchaseScheduleStatus.ts';
import MaterialTransferScheduleStatus from '@/application/model/enums/MaterialTransferScheduleStatus.ts';
import PurchaseShipmentProgress from '@/application/model/enums/PurchaseShipmentProgress.ts';
import PurchaseShipmentDestination from '@/application/model/enums/PurchaseShipmentDestination.ts';
import PurchaseRequestStatus from '@/application/model/enums/PurchaseRequestStatus.ts';

import MaterialDevOrderStatus from '@/application/model/enums/MaterialDevOrderStatus.ts';
import SettlementMethod from '@/application/model/enums/SettlementMethod.ts';
import InvoiceType from '@/application/model/enums/InvoiceType.ts';
import PurchasePurpose from '@/application/model/enums/PurchasePurpose.ts';
import MaterialReceiptStatus from '@/application/model/enums/MaterialReceiptStatus.ts';
import MaterialReceiptReceiveStatus from '@/application/model/enums/MaterialReceiptReceiveStatus.ts';
import MaterialRegisterOrderStatus from '@/application/model/enums/MaterialRegisterOrderStatus.ts';
import MaterialNature from '@/application/model/enums/MaterialNature.ts';
import BulkBudgetStatus from '@/application/model/enums/BulkBudgetStatus.ts';
import BulkTechnicStatus from '@/application/model/enums/BulkTechnicStatus.ts';
import TransportType from '@/application/model/enums/TransportType.ts';
import ProductionMaterialReturnStatus from '@/application/model/enums/ProductionMaterialReturnStatus.ts';
import WarehouseType from '@/application/model/enums/WarehouseType.ts';
import StockCollateOrderStatus from '@/application/model/enums/StockCollateOrderStatus.ts';
import StockStatus from '@/application/model/enums/StockStatus.ts';
import StockType from '@/application/model/enums/StockType.ts';
import MaterialStockType from '@/application/model/enums/MaterialStockType.ts';
import StockTransactionType from '@/application/model/enums/StockTransactionType.ts';
import StockTransactionBiz from '@/application/model/enums/StockTransactionBiz.ts';
import StockTransferOrderStatus from '@/application/model/enums/StockTransferOrderStatus.ts';
import StyleStatus from '@/application/model/enums/StyleStatus.ts';
import StyleCategory from '@/application/model/enums/StyleCategory.ts';
import SampleOrderStatus from '@/application/model/enums/SampleOrderStatus.ts';
import SampleOrderType from '@/application/model/enums/SampleOrderType.ts';
import SampleOrderResult from '@/application/model/enums/SampleOrderResult.ts';
import SampleOrderReceiptStatus from '@/application/model/enums/SampleOrderReceiptStatus.ts';
import SampleOrderDeliveryStatus from '@/application/model/enums/SampleOrderDeliveryStatus.ts';
import SampleProductionScheduleStatus from '@/application/model/enums/SampleProductionScheduleStatus.ts';
import SampleUsageStatus from '@/application/model/enums/SampleUsageStatus.ts';
import SampleUsagePurpose from '@/application/model/enums/SampleUsagePurpose.ts';
import ProductionScheduleStatus from '@/application/model/enums/ProductionScheduleStatus.ts';
import LogisticsBillRequestFeeType from '@/application/model/enums/LogisticsBillRequestFeeType.ts';
import PayeeType from '@/application/model/enums/PayeeType.ts';
import LogisticsBillRequestStatus from '@/application/model/enums/LogisticsBillRequestStatus.ts';
import LogisticsBillRequestItemStatus from '@/application/model/enums/LogisticsBillRequestItemStatus.ts';
import LogisticsBillPaymentStatus from '@/application/model/enums/LogisticsBillPaymentStatus.ts';
import ProductionTransferMode from '@/application/model/enums/ProductionTransferMode.ts';
import ProductionTransferStatus from '@/application/model/enums/ProductionTransferStatus.ts';
import OtherFeeStatus from '@/application/model/enums/OtherFeeStatus.ts';
import FeeRelationType from '@/application/model/enums/FeeRelationType.ts';
import InvoiceStatus from '@/application/model/enums/InvoiceStatus.ts';
import InvoiceMatchRequestStatus from '@/application/model/enums/InvoiceMatchRequestStatus.ts';
import PurchaseSettlementStatus from '@/application/model/enums/PurchaseSettlementStatus.ts';
import MaterialReceiptInvoiceStatus from '@/application/model/enums/MaterialReceiptInvoiceStatus.ts';
import BulkShipmentCostStatus from '@/application/model/enums/BulkShipmentCostStatus.ts';
import BulkCostStatus from '@/application/model/enums/BulkCostStatus.ts';
import BusinessMode from '@/application/model/enums/BusinessMode.ts';
import ProductionSettlementStatus from '@/application/model/enums/ProductionSettlementStatus.ts';
import DeliveryBookingSettlementStatus from '@/application/model/enums/DeliveryBookingSettlementStatus.ts';
import PaymentRequestStatus from '@/application/model/enums/PaymentRequestStatus.ts';
import PaymentRequestBiz from '@/application/model/enums/PaymentRequestBiz.ts';
import DeclarationElementType from '@/application/model/enums/DeclarationElementType.ts';
import MaterialRequestCategory from '@/application/model/enums/MaterialRequestCategory.ts';
import SasInvtHeadListType from '@/application/model/enums/SasInvtHeadListType.ts';
import SasNptsEmlHeadStatus from '@/application/model/enums/SasNptsEmlHeadStatus.ts';
import SasInvtHeadImpexpType from '@/application/model/enums/SasInvtHeadImpexpType.ts';
import MaterialInvoiceCounterpartRegisterStatus from '@/application/model/enums/MaterialInvoiceCounterpartRegisterStatus.ts';
import GarmentInvoiceCounterpartStatus from '@/application/model/enums/GarmentInvoiceCounterpartStatus.ts';
import OtherFeeCostStatus from '@/application/model/enums/OtherFeeCostStatus.ts';
import OtherFeeSettlementFeeStatus from '@/application/model/enums/OtherFeeSettlementFeeStatus.ts';
import SettlementType from '@/application/model/enums/SettlementType.ts';
import Incoterms from '@/application/model/enums/Incoterms.ts';
import FeeType from '@/application/model/enums/FeeType.ts';
import Region from '@/application/model/enums/Region.ts';
import SampleBomAcquireType from '@/application/model/enums/SampleBomAcquireType.ts';
import { SampleMaterialPurchaseStatusDisplay, SampleMaterialReceiveStatusDisplay } from '@/application/model/enums/SampleMaterialPurchaseStatus.ts';
import SampleMaterialRequestType from '@/application/model/enums/SampleMaterialRequestType.ts';
import BorrowObjectType from '@/application/model/enums/BorrowObjectType.ts';
import SampleGarmentType from '@/application/model/enums/SampleGarmentType.ts';
import SampleGarmentInboundStatus from '@/application/model/enums/SampleGarmentInboundStatus.ts';
import SampleGarmentOutboundStatus from '@/application/model/enums/SampleGarmentOutboundStatus.ts';
import SampleGarmentBorrowStatus from '@/application/model/enums/SampleGarmentBorrowStatus.ts';
import CustomsDeclarationStatus from '@/application/model/enums/CustomsDeclarationStatus.ts';
import SampleGarmentBorrowRecordType from '@/application/model/enums/SampleGarmentBorrowRecordType.ts';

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
  PurchasePurpose: Dictionary.fromObject(PurchasePurpose),
  PurchaseScheduleStatus: Dictionary.fromObject(PurchaseScheduleStatus),
  MaterialTransferScheduleStatus: Dictionary.fromObject(MaterialTransferScheduleStatus),
  MaterialStatus: Dictionary.fromObject(MaterialStatus),
  BulkMaterialStatus: Dictionary.fromObject(BulkMaterialStatus),
  VasBomItemStatus: Dictionary.fromObject(VasBomItemStatus),
  BulkMaterialAcquireType: Dictionary.fromObject(BulkMaterialAcquireType),
  BulkMaterialProgress: Dictionary.fromObject(BulkMaterialProgress),
  ProductionContractStatus: Dictionary.fromObject(ProductionContractStatus),
  BulkShipmentStatus: Dictionary.fromObject(BulkShipmentStatus),
  BulkShipmentMaterialRemainStatus: Dictionary.fromObject(BulkShipmentMaterialRemainStatus),
  DeliveryBookingStatus: Dictionary.fromObject(DeliveryBookingStatus),
  CustomsDeclarationStatus: Dictionary.fromObject(CustomsDeclarationStatus),
  DeliveryRequestStatus: Dictionary.fromObject(DeliveryRequestStatus),
  DeliveryType: Dictionary.fromObject(DeliveryType),
  DeliveryTradeMode: Dictionary.fromObject(DeliveryTradeMode),
  FeeAllocationMethod: Dictionary.fromObject(FeeAllocationMethod),
  PartnerType: Dictionary.fromObject(PartnerType),
  PurchaseOrderStatus: Dictionary.fromObject(PurchaseOrderStatus),
  SettlementStatus: Dictionary.fromObject(SettlementStatus),
  PurchaseShipmentProgress: Dictionary.fromObject(PurchaseShipmentProgress),
  PurchaseShipmentDestination: Dictionary.fromObject(PurchaseShipmentDestination),
  PurchaseRequestStatus: Dictionary.fromObject(PurchaseRequestStatus),
  MaterialDevOrderStatus: Dictionary.fromObject(MaterialDevOrderStatus),
  SettlementMethod: Dictionary.fromObject(SettlementMethod),
  InvoiceType: Dictionary.fromObject(InvoiceType),
  MaterialReceiptStatus: Dictionary.fromObject(MaterialReceiptStatus),
  MaterialReceiptReceiveStatus: Dictionary.fromObject(MaterialReceiptReceiveStatus),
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
  StyleCategory: Dictionary.fromObject(StyleCategory),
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
  PayeeType: Dictionary.fromObject(PayeeType),
  LogisticsBillRequestStatus: Dictionary.fromObject(LogisticsBillRequestStatus),
  LogisticsBillRequestItemStatus: Dictionary.fromObject(LogisticsBillRequestItemStatus),
  LogisticsBillPaymentStatus: Dictionary.fromObject(LogisticsBillPaymentStatus),
  OtherFeeStatus: Dictionary.fromObject(OtherFeeStatus),
  FeeRelationType: Dictionary.fromObject(FeeRelationType),
  InvoiceStatus: Dictionary.fromObject(InvoiceStatus),
  ProductionTransferMode: Dictionary.fromObject(ProductionTransferMode),
  ProductionTransferStatus: Dictionary.fromObject(ProductionTransferStatus),
  InvoiceMatchRequestStatus: Dictionary.fromObject(InvoiceMatchRequestStatus),
  PurchaseSettlementStatus: Dictionary.fromObject(PurchaseSettlementStatus),
  MaterialReceiptInvoiceStatus: Dictionary.fromObject(MaterialReceiptInvoiceStatus),
  BulkShipmentCostStatus: Dictionary.fromObject(BulkShipmentCostStatus),
  BulkCostStatus: Dictionary.fromObject(BulkCostStatus),
  BusinessMode: Dictionary.fromObject(BusinessMode),
  PaymentRequestStatus: Dictionary.fromObject(PaymentRequestStatus),
  PaymentRequestBiz: Dictionary.fromObject(PaymentRequestBiz),
  ProductionSettlementStatus: Dictionary.fromObject(ProductionSettlementStatus),
  DeliveryBookingSettlementStatus: Dictionary.fromObject(DeliveryBookingSettlementStatus),
  DeclarationElementType: Dictionary.fromObject(DeclarationElementType),
  MaterialRequestCategory: Dictionary.fromObject(MaterialRequestCategory),
  SasInvtHeadListType: Dictionary.fromObject(SasInvtHeadListType),
  SasNptsEmlHeadStatus: Dictionary.fromObject(SasNptsEmlHeadStatus),
  SasInvtHeadImpexpType: Dictionary.fromObject(SasInvtHeadImpexpType),
  MaterialInvoiceCounterpartRegisterStatus: Dictionary.fromObject(MaterialInvoiceCounterpartRegisterStatus),
  GarmentInvoiceCounterpartStatus: Dictionary.fromObject(GarmentInvoiceCounterpartStatus),
  OtherFeeCostStatus: Dictionary.fromObject(OtherFeeCostStatus),
  OtherFeeSettlementFeeStatus: Dictionary.fromObject(OtherFeeSettlementFeeStatus),
  SettlementType: Dictionary.fromObject(SettlementType),
  Incoterms: Dictionary.fromObject(Incoterms),
  FeeType: Dictionary.fromObject(FeeType),
  Region: Dictionary.fromObject(Region),
  SampleBomAcquireType: Dictionary.fromObject(SampleBomAcquireType),
  SampleMaterialPurchaseStatus: Dictionary.fromObject(SampleMaterialPurchaseStatusDisplay),
  SampleMaterialReceiveStatus: Dictionary.fromObject(SampleMaterialReceiveStatusDisplay),
  SampleMaterialRequestType: Dictionary.fromObject(SampleMaterialRequestType),
SampleGarmentType: Dictionary.fromObject(SampleGarmentType),
  SampleGarmentInboundStatus: Dictionary.fromObject(SampleGarmentInboundStatus),
  SampleGarmentOutboundStatus: Dictionary.fromObject(SampleGarmentOutboundStatus),
  BorrowObjectType: Dictionary.fromObject(BorrowObjectType),
  SampleGarmentBorrowStatus: Dictionary.fromObject(SampleGarmentBorrowStatus),
  SampleGarmentBorrowRecordType: Dictionary.fromObject(SampleGarmentBorrowRecordType),
};
