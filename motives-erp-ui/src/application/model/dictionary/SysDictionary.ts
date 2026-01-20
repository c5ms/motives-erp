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
import BulkPlanStatus from "@/application/model/enums/BulkPlanStatus.ts";
import BulkOrderBudgetStatus from "@/application/model/enums/BulkOrderBudgetStatus.ts";
import BulkOrderQuotationStatus from "@/application/model/enums/BulkOrderQuotationStatus.ts";
import BulkPlanBudgetStatus from "@/application/model/enums/BulkPlanBudgetStatus.ts";
import BulkMaterialStatus from "@/application/model/enums/BulkMaterialStatus.ts";
import BulkMaterialAcquireType from "@/application/model/enums/BulkMaterialAcquireType.ts";
import BulkMaterialProgress from "@/application/model/enums/BulkMaterialProgress.ts";
import BulkPlanMaterialStatus from "@/application/model/enums/BulkPlanMaterialStatus.ts";
import BulkOrderScheduleStatus from "@/application/model/enums/BulkOrderScheduleStatus.ts";
import ProductionPlanStatus from "@/application/model/enums/ProductionPlanStatus.ts";
import ProductionPlanType from "@/application/model/enums/ProductionPlanType.ts";
import ProductionRequirementType from "@/application/model/enums/ProductionRequirementType.ts";
import ProductionStatus from "@/application/model/enums/ProductionStatus.ts";
import StyleStatus from "@/application/model/enums/StyleStatus.ts";
import PurchaseSettlementBizType from "@/application/model/enums/PurchaseSettlementBizType.ts";
import SettlementBizType from "@/application/model/enums/SettlementBizType.ts";
import SettlementStatus from "@/application/model/enums/SettlementStatus.ts";
import ProductionMode from "@/application/model/enums/ProductionMode.ts";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import PurchaseContractStatus from "@/application/model/enums/PurchaseContractStatus.ts";
import PurchaseContractSettlementStatus from "@/application/model/enums/PurchaseContractSettlementStatus.ts";
import SettlementOrderStatus from "@/application/model/enums/SettlementOrderStatus.ts";
import SettlementOrderFeeDetailType from "@/application/model/enums/SettlementOrderFeeDetailType.ts";
import ProductionScheduleContractStatus from "@/application/model/enums/ProductionScheduleContractStatus.ts";
import ProductionScheduleMaterialRemainderStatus from "@/application/model/enums/ProductionScheduleMaterialRemainderStatus.ts";
import MaterialScheduleStatus from "@/application/model/enums/MaterialScheduleStatus.ts";
import PurchaseShipmentProgress from "@/application/model/enums/PurchaseShipmentProgress.ts";
import PurchaseShipmentDestination from "@/application/model/enums/PurchaseShipmentDestination.ts";
import InventoryType from "@/application/model/enums/InventoryType.ts";
import InventoryStatus from "@/application/model/enums/InventoryStatus.ts";
import InventorySource from "@/application/model/enums/InventorySource.ts";
import MaterialPreparationStatus from "@/application/model/enums/MaterialPreparationStatus.ts";
import MaterialPreparationPurpose from "@/application/model/enums/MaterialPreparationPurpose.ts";
import MaterialPlanPurpose from "@/application/model/enums/MaterialPlanPurpose.ts";
import FactoryMaterialRemainderStatus from "@/application/model/enums/FactoryMaterialRemainderStatus.ts";
import FactoryMaterialRemainStatus from "@/application/model/enums/FactoryMaterialRemainStatus.ts";
import MaterialReceiptType from "@/application/model/enums/MaterialReceiptType.ts";
import MaterialReceiptStatus from "@/application/model/enums/MaterialReceiptStatus.ts";
import MaterialNature from "@/application/model/enums/MaterialNature.ts";
import MaterialPriceStatus from "@/application/model/enums/MaterialPriceStatus.ts";
import BulkBudgetStatus from "@/application/model/enums/BulkBudgetStatus.ts";

export default {
  BizDictStatus: Dictionary.fromObject(BizDictStatus),
  BulkOrderStatus: Dictionary.fromObject(BulkOrderStatus),
  SupplierType: Dictionary.fromObject(SupplierType),
  PartnerStatus: Dictionary.fromObject(PartnerStatus),
  CompanyProfileStatus: Dictionary.fromObject(CompanyProfileStatus),
  ClauseType: Dictionary.fromObject(ClauseType),
  ClauseStatus: Dictionary.fromObject(ClauseStatus),
  BulkQuotationStatus: Dictionary.fromObject(BulkQuotationStatus),
  BulkPlanStatus: Dictionary.fromObject(BulkPlanStatus),
  MaterialCategory: Dictionary.fromObject(MaterialCategory),
  MaterialNature: Dictionary.fromObject(MaterialNature),
  ProductionScheduleContractStatus: Dictionary.fromObject(ProductionScheduleContractStatus),
  ProductionScheduleMaterialRemainderStatus: Dictionary.fromObject(ProductionScheduleMaterialRemainderStatus),
  MaterialPlanPurpose: Dictionary.fromObject(MaterialPlanPurpose),
  MaterialScheduleStatus: Dictionary.fromObject(MaterialScheduleStatus),
  MaterialStatus: Dictionary.fromObject(MaterialStatus),
  MaterialSource: Dictionary.fromObject(MaterialSource),
  BulkOrderBudgetStatus: Dictionary.fromObject(BulkOrderBudgetStatus),
  BulkOrderQuotationStatus: Dictionary.fromObject(BulkOrderQuotationStatus),
  BulkPlanBudgetStatus: Dictionary.fromObject(BulkPlanBudgetStatus),
  BulkPlanMaterialStatus: Dictionary.fromObject(BulkPlanMaterialStatus),
  BulkOrderScheduleStatus: Dictionary.fromObject(BulkOrderScheduleStatus),
  BulkMaterialStatus: Dictionary.fromObject(BulkMaterialStatus),
  BulkMaterialAcquireType: Dictionary.fromObject(BulkMaterialAcquireType),
  BulkMaterialProgress: Dictionary.fromObject(BulkMaterialProgress),
  ProductionPlanType: Dictionary.fromObject(ProductionPlanType),
  ProductionRequirementType: Dictionary.fromObject(ProductionRequirementType),
  ProductionPlanStatus: Dictionary.fromObject(ProductionPlanStatus),
  ProductionStatus: Dictionary.fromObject(ProductionStatus),
  StyleStatus: Dictionary.fromObject(StyleStatus),
  PurchaseSettlementBizType: Dictionary.fromObject(PurchaseSettlementBizType),
  SettlementBizType: Dictionary.fromObject(SettlementBizType),
  SettlementStatus: Dictionary.fromObject(SettlementStatus),
  ProductionMode: Dictionary.fromObject(ProductionMode),
  ProductionContractStatus: Dictionary.fromObject(ProductionContractStatus),
  PurchaseContractStatus: Dictionary.fromObject(PurchaseContractStatus),
  PurchaseContractSettlementStatus: Dictionary.fromObject(PurchaseContractSettlementStatus),
  SettlementOrderStatus: Dictionary.fromObject(SettlementOrderStatus),
  SettlementOrderFeeDetailType: Dictionary.fromObject(SettlementOrderFeeDetailType),
  PurchaseShipmentProgress: Dictionary.fromObject(PurchaseShipmentProgress),
  PurchaseShipmentDestination: Dictionary.fromObject(PurchaseShipmentDestination),
  InventoryType: Dictionary.fromObject(InventoryType),
  InventoryStatus: Dictionary.fromObject(InventoryStatus),
  InventorySource: Dictionary.fromObject(InventorySource),
  MaterialPreparationStatus: Dictionary.fromObject(MaterialPreparationStatus),
  MaterialPreparationPurpose: Dictionary.fromObject(MaterialPreparationPurpose),
  FactoryMaterialRemainderStatus: Dictionary.fromObject(FactoryMaterialRemainderStatus),
  FactoryMaterialRemainStatus: Dictionary.fromObject(FactoryMaterialRemainStatus),
  MaterialReceiptType: Dictionary.fromObject(MaterialReceiptType),
  MaterialReceiptStatus: Dictionary.fromObject(MaterialReceiptStatus),
  MaterialPriceStatus: Dictionary.fromObject(MaterialPriceStatus),
  BulkBudgetStatus: Dictionary.fromObject(BulkBudgetStatus),
};

