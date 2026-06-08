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
import ShipmentProgress from '@/application/model/enums/ShipmentProgress.ts';
import QuotationProgress from '@/application/model/enums/QuotationProgress.ts';
import BudgetProgress from '@/application/model/enums/BudgetProgress.ts';
import ProductionProgress from '@/application/model/enums/ProductionProgress.ts';
import DeliveryProgress from '@/application/model/enums/DeliveryProgress.ts';
import MaterialCheckProgress from '@/application/model/enums/MaterialCheckProgress.ts';
import BulkMaterialAcquireType from '@/application/model/enums/BulkMaterialAcquireType.ts';
import BulkMaterialProgress from '@/application/model/enums/BulkMaterialProgress.ts';
import ProductionContractStatus from '@/application/model/enums/ProductionContractStatus.ts';
import BulkShipmentStatus from '@/application/model/enums/BulkShipmentStatus.ts';
import BulkShipmentMaterialRemainStatus from '@/application/model/enums/BulkShipmentMaterialRemainStatus.ts';
import MaterialReturnProgress from '@/application/model/enums/MaterialReturnProgress.ts';

import ExportOrderStatus from '@/application/model/enums/ExportOrderStatus.ts';
import BulkShipmentOrderStatus from '@/application/model/enums/BulkShipmentOrderStatus.ts';
import ShipmentBookingStatus from '@/application/model/enums/ShipmentBookingStatus.ts';
import SinosureStatus from '@/application/model/enums/SinosureStatus.ts';
import SinosurePolicyNo from '@/application/model/enums/SinosurePolicyNo.ts';
import DeliveryType from '@/application/model/enums/DeliveryType.ts';
import CustomsType from '@/application/model/enums/CustomsType.ts';
import FeeAllocationMethod from '@/application/model/enums/FeeAllocationMethod.ts';
import PartnerType from '@/application/model/enums/PartnerType.ts';
import PurchaseOrderStatus from '@/application/model/enums/PurchaseOrderStatus.ts';
import SettlementStatus from '@/application/model/enums/SettlementStatus.ts';
import SettlementProgress from '@/application/model/enums/SettlementProgress.ts';
import ExportProgress from '@/application/model/enums/ExportProgress.ts';
import CostProgress from '@/application/model/enums/CostProgress.ts';
import BorrowClearProgress from '@/application/model/enums/BorrowClearProgress.ts';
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
import MaterialBatchStatus from '@/application/model/enums/MaterialBatchStatus.ts';
import MaterialRegisterOrderStatus from '@/application/model/enums/MaterialRegisterOrderStatus.ts';
import MaterialNature from '@/application/model/enums/MaterialNature.ts';
import BulkBudgetStatus from '@/application/model/enums/BulkBudgetStatus.ts';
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
import OtherFeeStatus from '@/application/model/enums/OtherFeeStatus.ts';
import FeeRelationType from '@/application/model/enums/FeeRelationType.ts';
import InvoiceStatus from '@/application/model/enums/InvoiceStatus.ts';
import InvoiceProgress from '@/application/model/enums/InvoiceProgress.ts';
import InvoiceMatchRequestStatus from '@/application/model/enums/InvoiceMatchRequestStatus.ts';
import PurchaseSettlementStatus from '@/application/model/enums/PurchaseSettlementStatus.ts';
import MaterialReceiptInvoiceStatus from '@/application/model/enums/MaterialReceiptInvoiceStatus.ts';
import BulkShipmentCostStatus from '@/application/model/enums/BulkShipmentCostStatus.ts';
import BulkCostStatus from '@/application/model/enums/BulkCostStatus.ts';
import BusinessMode from '@/application/model/enums/BusinessMode.ts';
import BulkShipmentBiz from '@/application/model/enums/BulkShipmentBiz.ts';
import MaterialExportBiz from '@/application/model/enums/MaterialExportBiz.ts';
import ProductionSettlementStatus from '@/application/model/enums/ProductionSettlementStatus.ts';
import LogisticsSettlementStatus from '@/application/model/enums/LogisticsSettlementStatus.ts';
import TariffSettlementStatus from '@/application/model/enums/TariffSettlementStatus.ts';
import PaymentRequestStatus from '@/application/model/enums/PaymentRequestStatus.ts';
import PaymentRequestBiz from '@/application/model/enums/PaymentRequestBiz.ts';
import PurchaseSampleApplicationStatus from '@/application/model/enums/PurchaseSampleApplicationStatus.ts';
import SampleCategory from '@/application/model/enums/SampleCategory.ts';
import ApplicationCategory from '@/application/model/enums/ApplicationCategory.ts';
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
import SampleGarmentInboundStatus from '@/application/model/enums/SampleGarmentInboundStatus.ts';
import SampleGarmentOutboundStatus from '@/application/model/enums/SampleGarmentOutboundStatus.ts';
import SampleGarmentSource from '@/application/model/enums/SampleGarmentSource.ts';
import SampleGarmentBorrowStatus from '@/application/model/enums/SampleGarmentBorrowStatus.ts';
import SampleGarmentBorrowTarget from '@/application/model/enums/SampleGarmentBorrowTarget.ts';
import SampleGarmentBorrowRecordType from '@/application/model/enums/SampleGarmentBorrowRecordType.ts';
import BuyerType from '@/application/model/enums/BuyerType.ts';
import ConsigneeType from '@/application/model/enums/ConsigneeType.ts';
import BookingProgress from '@/application/model/enums/BookingProgress.ts';
import ContainerMode from '@/application/model/enums/ContainerMode.ts';
import CollaboratorAccountStatus from '@/application/model/enums/CollaboratorAccountStatus.ts';
import DeptType from '@/application/model/enums/DeptType.ts';
import MaterialPriceType from '@/application/model/enums/MaterialPriceType.ts';
import MaterialPriceStatus from '@/application/model/enums/MaterialPriceStatus.ts';
import MaterialImportOrderStatus from '@/application/model/enums/MaterialImportOrderStatus.ts';
import MaterialExportOrderStatus from '@/application/model/enums/MaterialExportOrderStatus.ts';
import MaterialExportType from '@/application/model/enums/MaterialExportType.ts';
import GoodType from '@/application/model/enums/GoodType.ts';
import TransportOrderStatus from '@/application/model/enums/TransportOrderStatus.ts';
import TransportMode from '@/application/model/enums/TransportMode.ts';

export default {
  MaterialStockType: Dictionary.fromObject(MaterialStockType),
  BizDictStatus: Dictionary.fromObject(BizDictStatus),
  ShipmentProgress: Dictionary.fromObject(ShipmentProgress),
  BookingProgress: Dictionary.fromObject(BookingProgress),
  QuotationProgress: Dictionary.fromObject(QuotationProgress),
  BudgetProgress: Dictionary.fromObject(BudgetProgress),
  ProductionProgress: Dictionary.fromObject(ProductionProgress),
  MaterialCheckProgress: Dictionary.fromObject(MaterialCheckProgress),
  MaterialReturnProgress: Dictionary.fromObject(MaterialReturnProgress),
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
  
  ExportOrderStatus: Dictionary.fromObject(ExportOrderStatus),
  BulkShipmentOrderStatus: Dictionary.fromObject(BulkShipmentOrderStatus),
  ShipmentBookingStatus: Dictionary.fromObject(ShipmentBookingStatus),
  DeliveryType: Dictionary.fromObject(DeliveryType),
  CustomsType: Dictionary.fromObject(CustomsType),
  FeeAllocationMethod: Dictionary.fromObject(FeeAllocationMethod),
  PartnerType: Dictionary.fromObject(PartnerType),
  PurchaseOrderStatus: Dictionary.fromObject(PurchaseOrderStatus),
  SettlementStatus: Dictionary.fromObject(SettlementStatus),
  SettlementProgress: Dictionary.fromObject(SettlementProgress),
  ExportProgress: Dictionary.fromObject(ExportProgress),
  CostProgress: Dictionary.fromObject(CostProgress),
  BorrowClearProgress: Dictionary.fromObject(BorrowClearProgress),
  PurchaseShipmentProgress: Dictionary.fromObject(PurchaseShipmentProgress),
  PurchaseShipmentDestination: Dictionary.fromObject(PurchaseShipmentDestination),
  PurchaseRequestStatus: Dictionary.fromObject(PurchaseRequestStatus),
  MaterialDevOrderStatus: Dictionary.fromObject(MaterialDevOrderStatus),
  SettlementMethod: Dictionary.fromObject(SettlementMethod),
  InvoiceType: Dictionary.fromObject(InvoiceType),
  MaterialReceiptStatus: Dictionary.fromObject(MaterialReceiptStatus),
  MaterialBatchStatus: Dictionary.fromObject(MaterialBatchStatus),
  MaterialRegisterOrderStatus: Dictionary.fromObject(MaterialRegisterOrderStatus),
  BulkBudgetStatus: Dictionary.fromObject(BulkBudgetStatus),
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
  InvoiceProgress: Dictionary.fromObject(InvoiceProgress),
  InvoiceMatchRequestStatus: Dictionary.fromObject(InvoiceMatchRequestStatus),
  PurchaseSettlementStatus: Dictionary.fromObject(PurchaseSettlementStatus),
  MaterialReceiptInvoiceStatus: Dictionary.fromObject(MaterialReceiptInvoiceStatus),
  BulkShipmentCostStatus: Dictionary.fromObject(BulkShipmentCostStatus),
  BulkCostStatus: Dictionary.fromObject(BulkCostStatus),
  BusinessMode: Dictionary.fromObject(BusinessMode),
  BulkShipmentBiz: Dictionary.fromObject(BulkShipmentBiz),
  MaterialExportBiz: Dictionary.fromObject(MaterialExportBiz),
  PaymentRequestStatus: Dictionary.fromObject(PaymentRequestStatus),
  PaymentRequestBiz: Dictionary.fromObject(PaymentRequestBiz),
  PurchaseSampleApplicationStatus: Dictionary.fromObject(PurchaseSampleApplicationStatus),
  SampleCategory: Dictionary.fromObject(SampleCategory),
  ApplicationCategory: Dictionary.fromObject(ApplicationCategory),
  ProductionSettlementStatus: Dictionary.fromObject(ProductionSettlementStatus),
  LogisticsSettlementStatus: Dictionary.fromObject(LogisticsSettlementStatus),
  TariffSettlementStatus: Dictionary.fromObject(TariffSettlementStatus),
  SinosureStatus: Dictionary.fromObject(SinosureStatus),
  SinosurePolicyNo: Dictionary.fromObject(SinosurePolicyNo),
  MaterialRequestCategory: Dictionary.fromObject(MaterialRequestCategory),
  SasInvtHeadListType: Dictionary.fromObject(SasInvtHeadListType),
  SasNptsEmlHeadStatus: Dictionary.fromObject(SasNptsEmlHeadStatus),
  ContainerMode: Dictionary.fromObject(ContainerMode),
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
  SampleGarmentInboundStatus: Dictionary.fromObject(SampleGarmentInboundStatus),
  SampleGarmentOutboundStatus: Dictionary.fromObject(SampleGarmentOutboundStatus),
  SampleGarmentSource: Dictionary.fromObject(SampleGarmentSource),
  SampleGarmentBorrowStatus: Dictionary.fromObject(SampleGarmentBorrowStatus),
  SampleGarmentBorrowTarget: Dictionary.fromObject(SampleGarmentBorrowTarget),
  SampleGarmentBorrowRecordType: Dictionary.fromObject(SampleGarmentBorrowRecordType),
  BuyerType: Dictionary.fromObject(BuyerType),
  ConsigneeType: Dictionary.fromObject(ConsigneeType),
  CollaboratorAccountStatus: Dictionary.fromObject(CollaboratorAccountStatus),
  DeptType: Dictionary.fromObject(DeptType),
  MaterialPriceType: Dictionary.fromObject(MaterialPriceType),
  MaterialPriceStatus: Dictionary.fromObject(MaterialPriceStatus),
  MaterialImportOrderStatus: Dictionary.fromObject(MaterialImportOrderStatus),
  MaterialExportOrderStatus: Dictionary.fromObject(MaterialExportOrderStatus),
  MaterialExportType: Dictionary.fromObject(MaterialExportType),
  GoodType: Dictionary.fromObject(GoodType),
  TransportOrderStatus: Dictionary.fromObject(TransportOrderStatus),
  TransportMode: Dictionary.fromObject(TransportMode),
};
