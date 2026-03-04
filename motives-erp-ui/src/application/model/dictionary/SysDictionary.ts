import {Dictionary} from "@/framework/util/Dictionary.ts";
import BizDictStatus from "@/application/model/dict/BizDictStatus.ts";
import PartnerStatus from "@/application/model/dict/PartnerStatus.ts";
import CompanyStatus from "@/application/model/dict/CompanyStatus.ts";
import ClauseStatus from "@/application/model/dict/ClauseStatus.ts";
import BulkQuotationStatus from "@/application/model/dict/BulkQuotationStatus.ts";
import BulkOrderStatus from "@/application/model/dict/BulkOrderStatus.ts";
import MaterialCategory from "@/application/model/dict/MaterialCategory.ts";
import MaterialStatus from "@/application/model/dict/MaterialStatus.ts";
import MaterialSource from "@/application/model/dict/MaterialSource.ts";
import SupplierType from "@/application/model/dict/SupplierType.ts";
import ClauseType from "@/application/model/dict/ClauseType.ts";
import BulkBomStatus from "@/application/model/dict/BulkBomStatus.ts";
import BulkMaterialStatus from "@/application/model/dict/BulkMaterialStatus.ts";
import CompleteStatus from "@/application/model/dict/CompleteStatus.ts";
import BulkMaterialAcquireType from "@/application/model/dict/BulkMaterialAcquireType.ts";
import BulkMaterialProgress from "@/application/model/dict/BulkMaterialProgress.ts";
import PurchaseSettlementBizType from "@/application/model/dict/PurchaseSettlementBizType.ts";
import SettlementRequestBizType from "@/application/model/dict/SettlementRequestBizType.ts";
import SettlementRequestStatus from "@/application/model/dict/SettlementRequestStatus.ts";
import ProductionContractStatus from "@/application/model/dict/ProductionContractStatus.ts";
import BulkShipmentStatus from "@/application/model/dict/BulkShipmentStatus.ts";
import BulkShipmentDeliveryStatus from "@/application/model/dict/BulkShipmentDeliveryStatus.ts";
import BulkShipmentMaterialRemainStatus from "@/application/model/dict/BulkShipmentMaterialRemainStatus.ts";
import DeliveryBookingStatus from "@/application/model/dict/DeliveryBookingStatus.ts";
import DeliveryRequestStatus from "@/application/model/dict/DeliveryRequestStatus.ts";
import CusExpRequestStatus from "@/application/model/dict/CusExpRequestStatus.ts";
import CusExpDecStatus from "@/application/model/dict/CusExpDecStatus.ts";
import DeliveryType from "@/application/model/dict/DeliveryType.ts";
import FeeAllocationMethod from "@/application/model/dict/FeeAllocationMethod.ts";
import PartnerType from "@/application/model/dict/PartnerType.ts";
import MaterialPurchaseContractStatus from "@/application/model/dict/MaterialPurchaseContractStatus.ts";
import SettlementStatus from "@/application/model/dict/SettlementStatus.ts";
import SettlementRequestOrderStatus from "@/application/model/dict/SettlementRequestOrderStatus.ts";
import SettlementRequestOrderFeeDetailType from "@/application/model/dict/SettlementRequestOrderFeeDetailType.ts";
import MaterialPurchaseScheduleStatus from "@/application/model/dict/MaterialPurchaseScheduleStatus.ts";
import PurchaseShipmentProgress from "@/application/model/dict/PurchaseShipmentProgress.ts";
import PurchaseShipmentDestination from "@/application/model/dict/PurchaseShipmentDestination.ts";
import InventoryType from "@/application/model/dict/InventoryType.ts";
import InventoryStatus from "@/application/model/dict/InventoryStatus.ts";
import InventorySource from "@/application/model/dict/InventorySource.ts";
import MaterialPurchaseOrderStatus from "@/application/model/dict/MaterialPurchaseOrderStatus.ts";
import MaterialPurchaseOrderPurpose from "@/application/model/dict/MaterialPurchaseOrderPurpose.ts";
import MaterialSampleOrderStatus from "@/application/model/dict/MaterialSampleOrderStatus.ts";
import MaterialDevOrderStatus from "@/application/model/dict/MaterialDevOrderStatus.ts";
import SettlementMethod from "@/application/model/dict/SettlementMethod.ts";
import InvoiceType from "@/application/model/dict/InvoiceType.ts";
import MaterialRequestPurpose from "@/application/model/dict/MaterialRequestPurpose.ts";
import MaterialPurchaseReceiptStatus from "@/application/model/dict/MaterialPurchaseReceiptStatus.ts";
import MaterialPurchaseReturnStatus from "@/application/model/dict/MaterialPurchaseReturnStatus.ts";
import MaterialRegisterOrderStatus from "@/application/model/dict/MaterialRegisterOrderStatus.ts";
import MaterialNature from "@/application/model/dict/MaterialNature.ts";
import BulkBudgetStatus from "@/application/model/dict/BulkBudgetStatus.ts";
import BulkTechnicStatus from "@/application/model/dict/BulkTechnicStatus.ts";
import TransportType from "@/application/model/dict/TransportType.ts";
import InventoryTransferOrderStatus from "@/application/model/dict/InventoryTransferOrderStatus.ts";
import InventoryTransferOrderBusinessType from "@/application/model/dict/InventoryTransferOrderBusinessType.ts";
import InventoryTransferOrderType from "@/application/model/dict/InventoryTransferOrderType.ts";
import InventoryLocationType from "@/application/model/dict/InventoryLocationType.ts";
import ProductionMaterialReturnStatus from "@/application/model/dict/ProductionMaterialReturnStatus.ts";
import WarehouseType from "@/application/model/dict/WarehouseType.ts";
import InventoryLogWay from "@/application/model/dict/InventoryLogWay.ts";
import InventoryLogOperation from "@/application/model/dict/InventoryLogOperation.ts";
import InventoryCollateOrderStatus from "@/application/model/dict/InventoryCollateOrderStatus.ts";
import StyleStatus from "@/application/model/dict/StyleStatus.ts";
import SampleOrderStatus from "@/application/model/dict/SampleOrderStatus.ts";
import SampleOrderType from "@/application/model/dict/SampleOrderType.ts";
import SampleOrderResult from "@/application/model/dict/SampleOrderResult.ts";
import SampleOrderReceiptStatus from "@/application/model/dict/SampleOrderReceiptStatus.ts";
import SampleOrderDeliveryStatus from "@/application/model/dict/SampleOrderDeliveryStatus.ts";
import SampleProductionScheduleStatus from "@/application/model/dict/SampleProductionScheduleStatus.ts";
import SampleUsageStatus from "@/application/model/dict/SampleUsageStatus.ts";
import SampleUsagePurpose from "@/application/model/dict/SampleUsagePurpose.ts";
import ProductionScheduleStatus from "@/application/model/dict/ProductionScheduleStatus.ts";
import ShareBillRequestFeeType from "@/application/model/dict/ShareBillRequestFeeType.ts";
import ShareBillRequestPayeeType from "@/application/model/dict/ShareBillRequestPayeeType.ts";
import ShareBillRequestStatus from "@/application/model/dict/ShareBillRequestStatus.ts";
import ShareLogisticsBillStatus from "@/application/model/dict/ShareLogisticsBillStatus.ts";

export default {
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
  MaterialCategory: Dictionary.fromObject(MaterialCategory),
  MaterialNature: Dictionary.fromObject(MaterialNature),
  MaterialRequestPurpose: Dictionary.fromObject(MaterialRequestPurpose),
  MaterialPurchaseScheduleStatus: Dictionary.fromObject(MaterialPurchaseScheduleStatus),
  MaterialStatus: Dictionary.fromObject(MaterialStatus),
  MaterialSource: Dictionary.fromObject(MaterialSource),
  BulkMaterialStatus: Dictionary.fromObject(BulkMaterialStatus),
  BulkMaterialAcquireType: Dictionary.fromObject(BulkMaterialAcquireType),
  BulkMaterialProgress: Dictionary.fromObject(BulkMaterialProgress),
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
  CusExpDecStatus: Dictionary.fromObject(CusExpDecStatus),
  DeliveryType: Dictionary.fromObject(DeliveryType),
  FeeAllocationMethod: Dictionary.fromObject(FeeAllocationMethod),
  PartnerType: Dictionary.fromObject(PartnerType),
  MaterialPurchaseContractStatus: Dictionary.fromObject(MaterialPurchaseContractStatus),
  SettlementStatus: Dictionary.fromObject(SettlementStatus),
  SettlementRequestOrderStatus: Dictionary.fromObject(SettlementRequestOrderStatus),
  SettlementRequestOrderFeeDetailType: Dictionary.fromObject(SettlementRequestOrderFeeDetailType),
  PurchaseShipmentProgress: Dictionary.fromObject(PurchaseShipmentProgress),
  PurchaseShipmentDestination: Dictionary.fromObject(PurchaseShipmentDestination),
  InventoryType: Dictionary.fromObject(InventoryType),
  InventoryStatus: Dictionary.fromObject(InventoryStatus),
  InventorySource: Dictionary.fromObject(InventorySource),
  MaterialPurchaseOrderStatus: Dictionary.fromObject(MaterialPurchaseOrderStatus),
  MaterialPurchaseOrderPurpose: Dictionary.fromObject(MaterialPurchaseOrderPurpose),
  MaterialSampleOrderStatus: Dictionary.fromObject(MaterialSampleOrderStatus),
  MaterialDevOrderStatus: Dictionary.fromObject(MaterialDevOrderStatus),
  SettlementMethod: Dictionary.fromObject(SettlementMethod),
  InvoiceType: Dictionary.fromObject(InvoiceType),
  MaterialPurchaseReceiptStatus: Dictionary.fromObject(MaterialPurchaseReceiptStatus),
  MaterialPurchaseReturnStatus: Dictionary.fromObject(MaterialPurchaseReturnStatus),
  MaterialRegisterOrderStatus: Dictionary.fromObject(MaterialRegisterOrderStatus),
  BulkBudgetStatus: Dictionary.fromObject(BulkBudgetStatus),
  BulkTechnicStatus: Dictionary.fromObject(BulkTechnicStatus),
  TransportType: Dictionary.fromObject(TransportType),
  InventoryTransferOrderStatus: Dictionary.fromObject(InventoryTransferOrderStatus),
  InventoryTransferOrderBusinessType: Dictionary.fromObject(InventoryTransferOrderBusinessType),
  InventoryTransferOrderType: Dictionary.fromObject(InventoryTransferOrderType),
  InventoryLocationType: Dictionary.fromObject(InventoryLocationType),
  ProductionMaterialReturnStatus: Dictionary.fromObject(ProductionMaterialReturnStatus),
  WarehouseType: Dictionary.fromObject(WarehouseType),
  InventoryLogWay: Dictionary.fromObject(InventoryLogWay),
  InventoryLogOperation: Dictionary.fromObject(InventoryLogOperation),
  InventoryCollateOrderStatus: Dictionary.fromObject(InventoryCollateOrderStatus),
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
  ShareBillRequestFeeType: Dictionary.fromObject(ShareBillRequestFeeType),
  ShareBillRequestPayeeType: Dictionary.fromObject(ShareBillRequestPayeeType),
  ShareBillRequestStatus: Dictionary.fromObject(ShareBillRequestStatus),
  ShareLogisticsBillStatus: Dictionary.fromObject(ShareLogisticsBillStatus),
};

