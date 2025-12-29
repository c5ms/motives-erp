import BizDictStatus from "@/application/model/enums/BizDictStatus.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import CompanyProfileStatus from "@/application/model/enums/CompanyProfileStatus.ts";
import ClauseStatus from "@/application/model/enums/ClauseStatus.ts";
import BulkQuotationStatus from "@/application/model/enums/BulkQuotationStatus.ts";
import BulkOrderStatus from "@/application/model/enums/BulkOrderStatus.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import MaterialStatus from "@/application/model/enums/MaterialStatus.ts";
import BulkOrderType from "@/application/model/enums/BulkOrderType.ts";
import SupplierType from "@/application/model/enums/SupplierType.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import BulkPlanStatus from "@/application/model/enums/BulkPlanStatus.ts";
import BulkOrderBudgetStatus from "@/application/model/enums/BulkOrderBudgetStatus.ts";
import BulkOrderQuotationStatus from "@/application/model/enums/BulkOrderQuotationStatus.ts";
import BulkPlanBudgetStatus from "@/application/model/enums/BulkPlanBudgetStatus.ts";
import BulkMaterialStatus from "@/application/model/enums/BulkMaterialStatus.ts";
import BulkMaterialAcquireType from "@/application/model/enums/BulkMaterialAcquireType.ts";
import BulkMaterialProgress from "@/application/model/enums/BulkMaterialProgress.ts";
import SupplierMaterialStatus from "@/application/model/enums/SupplierMaterialStatus.ts";
import BulkPlanMaterialStatus from "@/application/model/enums/BulkPlanMaterialStatus.ts";
import BulkOrderScheduleStatus from "@/application/model/enums/BulkOrderScheduleStatus.ts";
import ProductionPlanStatus from "@/application/model/enums/ProductionPlanStatus.ts";
import ProductionPlanType from "@/application/model/enums/ProductionPlanType.ts";
import ProductionRequirementType from "@/application/model/enums/ProductionRequirementType.ts";
import ProductionStatus from "@/application/model/enums/ProductionStatus.ts";
import StyleStatus from "@/application/model/enums/StyleStatus.ts";
import PurchaseSettlementBizType from "@/application/model/enums/PurchaseSettlementBizType.ts";
import SettlementStatus from "@/application/model/enums/SettlementStatus.ts";
import ProductionMode from "@/application/model/enums/ProductionMode.ts";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import PurchaseContractStatus from "@/application/model/enums/PurchaseContractStatus.ts";
import PurchaseContractSettlementStatus from "@/application/model/enums/PurchaseContractSettlementStatus.ts";
import PurchaseType from "@/application/model/enums/PurchaseType.ts";
import PurchasePurpose from "@/application/model/enums/PurchasePurpose.ts";
import SettlementOrderStatus from "@/application/model/enums/SettlementOrderStatus.ts";
import SettlementOrderFeeDetailType from "@/application/model/enums/SettlementOrderFeeDetailType.ts";
import {Dictionary} from "@/framework/util/Dictionary.ts";
import MaterialScheduleContractStatus from "@/application/model/enums/MaterialScheduleContractStatus.ts";
import ProductionScheduleContractStatus from "@/application/model/enums/ProductionScheduleContractStatus.ts";
import PurchaseShipmentProgress from "@/application/model/enums/PurchaseShipmentProgress.ts";
import PurchaseShipmentDestination from "@/application/model/enums/PurchaseShipmentDestination.ts";

export default {
  BizDictStatus: Dictionary.fromObject(BizDictStatus),
  BulkOrderType: Dictionary.fromObject(BulkOrderType),
  BulkOrderStatus: Dictionary.fromObject(BulkOrderStatus),
  SupplierType: Dictionary.fromObject(SupplierType),
  PartnerStatus: Dictionary.fromObject(PartnerStatus),
  CompanyProfileStatus: Dictionary.fromObject(CompanyProfileStatus),
  ClauseType: Dictionary.fromObject(ClauseType),
  ClauseStatus: Dictionary.fromObject(ClauseStatus),
  BulkQuotationStatus: Dictionary.fromObject(BulkQuotationStatus),
  BulkPlanStatus: Dictionary.fromObject(BulkPlanStatus),
  MaterialCategory: Dictionary.fromObject(MaterialCategory),
  MaterialScheduleContractStatus: Dictionary.fromObject(MaterialScheduleContractStatus),
  ProductionScheduleContractStatus: Dictionary.fromObject(ProductionScheduleContractStatus),
  MaterialStatus: Dictionary.fromObject(MaterialStatus),
  BulkOrderBudgetStatus: Dictionary.fromObject(BulkOrderBudgetStatus),
  BulkOrderQuotationStatus: Dictionary.fromObject(BulkOrderQuotationStatus),
  BulkPlanBudgetStatus: Dictionary.fromObject(BulkPlanBudgetStatus),
  BulkPlanMaterialStatus: Dictionary.fromObject(BulkPlanMaterialStatus),
  BulkOrderScheduleStatus: Dictionary.fromObject(BulkOrderScheduleStatus),
  BulkMaterialStatus: Dictionary.fromObject(BulkMaterialStatus),
  BulkMaterialAcquireType: Dictionary.fromObject(BulkMaterialAcquireType),
  BulkMaterialProgress: Dictionary.fromObject(BulkMaterialProgress),
  SupplierMaterialStatus: Dictionary.fromObject(SupplierMaterialStatus),
  ProductionPlanType: Dictionary.fromObject(ProductionPlanType),
  ProductionRequirementType: Dictionary.fromObject(ProductionRequirementType),
  ProductionPlanStatus: Dictionary.fromObject(ProductionPlanStatus),
  ProductionStatus: Dictionary.fromObject(ProductionStatus),
  StyleStatus: Dictionary.fromObject(StyleStatus),
  PurchaseType: Dictionary.fromObject(PurchaseType),
  PurchasePurpose: Dictionary.fromObject(PurchasePurpose),
  PurchaseSettlementBizType: Dictionary.fromObject(PurchaseSettlementBizType),
  SettlementStatus: Dictionary.fromObject(SettlementStatus),
  ProductionMode: Dictionary.fromObject(ProductionMode),
  ProductionContractStatus: Dictionary.fromObject(ProductionContractStatus),
  PurchaseContractStatus: Dictionary.fromObject(PurchaseContractStatus),
  PurchaseContractSettlementStatus: Dictionary.fromObject(PurchaseContractSettlementStatus),
  SettlementOrderStatus: Dictionary.fromObject(SettlementOrderStatus),
  SettlementOrderFeeDetailType: Dictionary.fromObject(SettlementOrderFeeDetailType),
  PurchaseShipmentProgress: Dictionary.fromObject(PurchaseShipmentProgress),
  PurchaseShipmentDestination: Dictionary.fromObject(PurchaseShipmentDestination),
};

