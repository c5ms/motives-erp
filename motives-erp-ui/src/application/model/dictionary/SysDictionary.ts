import {Dictionary} from "@/framework/util/Dictionary.ts";
import BizDictStatus from "@/application/model/enums/BizDictStatus.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import CompanyProfileStatus from "@/application/model/enums/CompanyProfileStatus.ts";
import ClauseStatus from "@/application/model/enums/ClauseStatus.ts";
import BulkQuotationStatus from "@/application/model/enums/BulkQuotationStatus.ts";
import BulkOrderStatus from "@/application/model/enums/BulkOrderStatus.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import MaterialStatus from "@/application/model/enums/MaterialStatus.ts";
import MaterialSource from "@/application/model/enums/MaterialSource.ts";
import SupplierType from "@/application/model/enums/SupplierType.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import BulkBomStatus from "@/application/model/enums/BulkBomStatus.ts";
import BulkMaterialStatus from "@/application/model/enums/BulkMaterialStatus.ts";
import IsCompleted from "@/application/model/enums/IsCompleted.ts";
import BulkMaterialAcquireType from "@/application/model/enums/BulkMaterialAcquireType.ts";
import BulkMaterialProgress from "@/application/model/enums/BulkMaterialProgress.ts";
import ProductionRequestStatus from "@/application/model/enums/ProductionRequestStatus.ts";
import ProductionRequestType from "@/application/model/enums/ProductionRequestType.ts";
import PurchaseSettlementBizType from "@/application/model/enums/PurchaseSettlementBizType.ts";
import SettlementRequestBizType from "@/application/model/enums/SettlementRequestBizType.ts";
import SettlementRequestStatus from "@/application/model/enums/SettlementRequestStatus.ts";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import BulkShipmentStatus from "@/application/model/enums/BulkShipmentStatus.ts";
import BulkShipmentDeliveryStatus from "@/application/model/enums/BulkShipmentDeliveryStatus.ts";
import BulkShipmentMaterialRemainStatus from "@/application/model/enums/BulkShipmentMaterialRemainStatus.ts";
import DeliveryBookingStatus from "@/application/model/enums/DeliveryBookingStatus.ts";
import DeliveryRequestStatus from "@/application/model/enums/DeliveryRequestStatus.ts";
import CusExpRequestStatus from "@/application/model/enums/CusExpRequestStatus.ts";
import DeliveryType from "@/application/model/enums/DeliveryType.ts";
import FeeAllocationMethod from "@/application/model/enums/FeeAllocationMethod.ts";
import PartnerType from "@/application/model/enums/PartnerType.ts";
import MaterialPurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";
import MaterialPurchaseContractSettlementStatus from "@/application/model/enums/MaterialPurchaseContractSettlementStatus.ts";
import SettlementRequestOrderStatus from "@/application/model/enums/SettlementRequestOrderStatus.ts";
import SettlementRequestOrderFeeDetailType from "@/application/model/enums/SettlementRequestOrderFeeDetailType.ts";
import ProductionScheduleContractStatus from "@/application/model/enums/ProductionScheduleContractStatus.ts";
import ProductionScheduleMaterialRemainderStatus from "@/application/model/enums/ProductionScheduleMaterialRemainderStatus.ts";
import MaterialPurchaseStatus from "@/application/model/enums/MaterialPurchaseStatus.ts";
import PurchaseShipmentProgress from "@/application/model/enums/PurchaseShipmentProgress.ts";
import PurchaseShipmentDestination from "@/application/model/enums/PurchaseShipmentDestination.ts";
import InventoryType from "@/application/model/enums/InventoryType.ts";
import InventoryStatus from "@/application/model/enums/InventoryStatus.ts";
import InventorySource from "@/application/model/enums/InventorySource.ts";
import MaterialPreparationStatus from "@/application/model/enums/MaterialPrepOrderStatus.ts";
import MaterialPreparationPurpose from "@/application/model/enums/MaterialPrepOrderPurpose.ts";
import MaterialSampleOrderStatus from "@/application/model/enums/MaterialSampleOrderStatus.ts";
import MaterialDevOrderStatus from "@/application/model/enums/MaterialDevOrderStatus.ts";
import SettlementMethod from "@/application/model/enums/SettlementMethod.ts";
import InvoiceType from "@/application/model/enums/InvoiceType.ts";
import MaterialRequestPurpose from "@/application/model/enums/MaterialRequestPurpose.ts";
import ProductionStockOrderStatus from "@/application/model/enums/ProductionStockOrderStatus.ts";
import MaterialReceiptType from "@/application/model/enums/MaterialReceiptType.ts";
import MaterialReceiptStatus from "@/application/model/enums/MaterialReceiptStatus.ts";
import MaterialRegisterOrderStatus from "@/application/model/enums/MaterialRegisterOrderStatus.ts";
import MaterialNature from "@/application/model/enums/MaterialNature.ts";
import MaterialPriceStatus from "@/application/model/enums/MaterialPriceStatus.ts";
import BulkBudgetStatus from "@/application/model/enums/BulkBudgetStatus.ts";
import TechnicManualStatus from "@/application/model/enums/TechnicManualStatus.ts";
import TransportType from "@/application/model/enums/TransportType.ts";
import InventoryTransferOrderStatus from "@/application/model/enums/InventoryTransferOrderStatus.ts";
import InventoryTransferOrderBusinessType from "@/application/model/enums/InventoryTransferOrderBusinessType.ts";
import InventoryTransferOrderType from "@/application/model/enums/InventoryTransferOrderType.ts";
import InventoryLocationType from "@/application/model/enums/InventoryLocationType.ts";

export default {
  BizDictStatus: Dictionary.fromObject(BizDictStatus),
  IsCompleted: Dictionary.fromObject(IsCompleted),
  BulkOrderStatus: Dictionary.fromObject(BulkOrderStatus),
  SupplierType: Dictionary.fromObject(SupplierType),
  PartnerStatus: Dictionary.fromObject(PartnerStatus),
  CompanyProfileStatus: Dictionary.fromObject(CompanyProfileStatus),
  ClauseType: Dictionary.fromObject(ClauseType),
  ClauseStatus: Dictionary.fromObject(ClauseStatus),
  BulkQuotationStatus: Dictionary.fromObject(BulkQuotationStatus),
  BulkBomStatus: Dictionary.fromObject(BulkBomStatus),
  MaterialCategory: Dictionary.fromObject(MaterialCategory),
  MaterialNature: Dictionary.fromObject(MaterialNature),
  ProductionScheduleContractStatus: Dictionary.fromObject(ProductionScheduleContractStatus),
  ProductionScheduleMaterialRemainderStatus: Dictionary.fromObject(ProductionScheduleMaterialRemainderStatus),
  MaterialRequestPurpose: Dictionary.fromObject(MaterialRequestPurpose),
  MaterialPurchaseStatus: Dictionary.fromObject(MaterialPurchaseStatus),
  MaterialStatus: Dictionary.fromObject(MaterialStatus),
  MaterialSource: Dictionary.fromObject(MaterialSource),
  BulkMaterialStatus: Dictionary.fromObject(BulkMaterialStatus),
  BulkMaterialAcquireType: Dictionary.fromObject(BulkMaterialAcquireType),
  BulkMaterialProgress: Dictionary.fromObject(BulkMaterialProgress),
  ProductionRequestType: Dictionary.fromObject(ProductionRequestType),
  ProductionRequestStatus: Dictionary.fromObject(ProductionRequestStatus),
  PurchaseSettlementBizType: Dictionary.fromObject(PurchaseSettlementBizType),
  SettlementBizType: Dictionary.fromObject(SettlementRequestBizType),
  SettlementRequestStatus: Dictionary.fromObject(SettlementRequestStatus),
  ProductionContractStatus: Dictionary.fromObject(ProductionContractStatus),
  BulkShipmentStatus: Dictionary.fromObject(BulkShipmentStatus),
  BulkShipmentDeliveryStatus: Dictionary.fromObject(BulkShipmentDeliveryStatus),
  BulkShipmentMaterialRemainStatus: Dictionary.fromObject(BulkShipmentMaterialRemainStatus),
  DeliveryBookingStatus: Dictionary.fromObject(DeliveryBookingStatus),
  DeliveryRequestStatus: Dictionary.fromObject(DeliveryRequestStatus),
  CusExpRequestStatus: Dictionary.fromObject(CusExpRequestStatus),
  DeliveryType: Dictionary.fromObject(DeliveryType),
  FeeAllocationMethod: Dictionary.fromObject(FeeAllocationMethod),
  PartnerType: Dictionary.fromObject(PartnerType),
  MaterialPurchaseContractStatus: Dictionary.fromObject(MaterialPurchaseContractStatus),
  MaterialPurchaseContractSettlementStatus: Dictionary.fromObject(MaterialPurchaseContractSettlementStatus),
  SettlementRequestOrderStatus: Dictionary.fromObject(SettlementRequestOrderStatus),
  SettlementRequestOrderFeeDetailType: Dictionary.fromObject(SettlementRequestOrderFeeDetailType),
  PurchaseShipmentProgress: Dictionary.fromObject(PurchaseShipmentProgress),
  PurchaseShipmentDestination: Dictionary.fromObject(PurchaseShipmentDestination),
  InventoryType: Dictionary.fromObject(InventoryType),
  InventoryStatus: Dictionary.fromObject(InventoryStatus),
  InventorySource: Dictionary.fromObject(InventorySource),
  MaterialPreparationStatus: Dictionary.fromObject(MaterialPreparationStatus),
  MaterialPreparationPurpose: Dictionary.fromObject(MaterialPreparationPurpose),
  MaterialSampleOrderStatus: Dictionary.fromObject(MaterialSampleOrderStatus),
  MaterialDevOrderStatus: Dictionary.fromObject(MaterialDevOrderStatus),
  SettlementMethod: Dictionary.fromObject(SettlementMethod),
  InvoiceType: Dictionary.fromObject(InvoiceType),
  ProductionStockOrderStatus: Dictionary.fromObject(ProductionStockOrderStatus),
  MaterialReceiptType: Dictionary.fromObject(MaterialReceiptType),
  MaterialReceiptStatus: Dictionary.fromObject(MaterialReceiptStatus),
  MaterialRegisterOrderStatus: Dictionary.fromObject(MaterialRegisterOrderStatus),
  MaterialPriceStatus: Dictionary.fromObject(MaterialPriceStatus),
  BulkBudgetStatus: Dictionary.fromObject(BulkBudgetStatus),
  TechnicManualStatus: Dictionary.fromObject(TechnicManualStatus),
  TransportType: Dictionary.fromObject(TransportType),
  InventoryTransferOrderStatus: Dictionary.fromObject(InventoryTransferOrderStatus),
  InventoryTransferOrderBusinessType: Dictionary.fromObject(InventoryTransferOrderBusinessType),
  InventoryTransferOrderType: Dictionary.fromObject(InventoryTransferOrderType),
  InventoryLocationType: Dictionary.fromObject(InventoryLocationType),
};

