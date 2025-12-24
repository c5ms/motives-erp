import BizDictStatus from "@/application/model/enums/BizDictStatus.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import CompanyProfileStatus from "@/application/model/enums/CompanyProfileStatus.ts";
import ClauseStatus from "@/application/model/enums/ClauseStatus.ts";
import QuotationStatus from "@/application/model/enums/QuotationStatus.ts";
import SalesOrderStatus from "@/application/model/enums/SalesOrderStatus.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import MaterialStatus from "@/application/model/enums/MaterialStatus.ts";
import SalesOrderType from "@/application/model/enums/SalesOrderType.ts";
import SupplierType from "@/application/model/enums/SupplierType.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import SalesOrderPlanStatus from "@/application/model/enums/SalesOrderPlanStatus.ts";
import SalesOrderBudgetStatus from "@/application/model/enums/SalesOrderBudgetStatus.ts";
import SalesOrderQuotationStatus from "@/application/model/enums/SalesOrderQuotationStatus.ts";
import SalesOrderPlanBudgetStatus from "@/application/model/enums/SalesOrderPlanBudgetStatus.ts";
import SalesOrderMaterialStatus from "@/application/model/enums/SalesOrderMaterialStatus.ts";
import SalesOrderMaterialAcquireType from "@/application/model/enums/SalesOrderMaterialAcquireType.ts";
import SalesOrderMaterialProgress from "@/application/model/enums/SalesOrderMaterialProgress.ts";
import SupplierMaterialStatus from "@/application/model/enums/SupplierMaterialStatus.ts";
import SalesOrderPlanMaterialStatus from "@/application/model/enums/SalesOrderPlanMaterialStatus.ts";
import SalesOrderScheduleStatus from "@/application/model/enums/SalesOrderScheduleStatus.ts";
import MaterialPlanStatus from "@/application/model/enums/MaterialPlanStatus.ts";
import MaterialPlanType from "@/application/model/enums/MaterialPlanType.ts";
import MaterialRequirementStatus from "@/application/model/enums/MaterialRequirementStatus.ts";
import MaterialFulfillmentType from "@/application/model/enums/MaterialFulfillmentType.ts";
import ProductionPlanStatus from "@/application/model/enums/ProductionPlanStatus.ts";
import ProductionPlanType from "@/application/model/enums/ProductionPlanType.ts";
import ProductionRequirementType from "@/application/model/enums/ProductionRequirementType.ts";
import ProductionStatus from "@/application/model/enums/ProductionStatus.ts";
import DeliveryPlanStatus from "@/application/model/enums/DeliveryPlanStatus.ts";
import DeliveryPlanType from "@/application/model/enums/DeliveryPlanType.ts";
import DeliveryRequirementType from "@/application/model/enums/DeliveryRequirementType.ts";
import DeliveryStatus from "@/application/model/enums/DeliveryStatus.ts";
import StyleStatus from "@/application/model/enums/StyleStatus.ts";
import PurchaseSettlementBizType from "@/application/model/enums/PurchaseSettlementBizType.ts";
import SettlementStatus from "@/application/model/enums/SettlementStatus.ts";
import ProductionMode from "@/application/model/enums/ProductionMode.ts";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import PurchaseContractStatus from "@/application/model/enums/PurchaseContractStatus.ts";
import MaterialPurchaseOrderStatus from "@/application/model/enums/MaterialPurchaseOrderStatus.ts";
import MaterialPurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";
import PurchaseType from "@/application/model/enums/PurchaseType.ts";
import PurchasePurpose from "@/application/model/enums/PurchasePurpose.ts";
import SettlementOrderStatus from "@/application/model/enums/SettlementOrderStatus.ts";
import MaterialDeliveryDestinationType from "@/application/model/enums/MaterialDeliveryDestinationType.ts";
import MaterialDeliveryProgress from "@/application/model/enums/MaterialDeliveryProgress.ts";
import MaterialDeliveryNotesStatus from "@/application/model/enums/MaterialDeliveryNotesStatus.ts";
import PurchaseDeliveryDestinationType from "@/application/model/enums/PurchaseDeliveryDestinationType.ts";
import PurchaseDeliveryProgress from "@/application/model/enums/PurchaseDeliveryProgress.ts";
import PurchaseDeliveryNotesStatus from "@/application/model/enums/PurchaseDeliveryNotesStatus.ts";
import SettlementOrderFeeDetailType from "@/application/model/enums/SettlementOrderFeeDetailType.ts";
import MaterialPurchaseOtherFeeStatus from "@/application/model/enums/MaterialPurchaseOtherFeeStatus.ts";
import {Dictionary} from "@/framework/util/Dictionary.ts";

export default {
  BizDictStatus: Dictionary.fromObject(BizDictStatus),
  SalesOrderType: Dictionary.fromObject(SalesOrderType),
  SalesOrderStatus: Dictionary.fromObject(SalesOrderStatus),
  SupplierType: Dictionary.fromObject(SupplierType),
  PartnerStatus: Dictionary.fromObject(PartnerStatus),
  CompanyProfileStatus: Dictionary.fromObject(CompanyProfileStatus),
  ClauseType: Dictionary.fromObject(ClauseType),
  ClauseStatus: Dictionary.fromObject(ClauseStatus),
  QuotationStatus: Dictionary.fromObject(QuotationStatus),
  SalesOrderPlanStatus: Dictionary.fromObject(SalesOrderPlanStatus),
  MaterialCategory: Dictionary.fromObject(MaterialCategory),
  MaterialStatus: Dictionary.fromObject(MaterialStatus),
  SalesOrderBudgetStatus: Dictionary.fromObject(SalesOrderBudgetStatus),
  SalesOrderQuotationStatus: Dictionary.fromObject(SalesOrderQuotationStatus),
  SalesOrderPlanBudgetStatus: Dictionary.fromObject(SalesOrderPlanBudgetStatus),
  SalesOrderPlanMaterialStatus: Dictionary.fromObject(SalesOrderPlanMaterialStatus),
  SalesOrderScheduleStatus: Dictionary.fromObject(SalesOrderScheduleStatus),
  SalesOrderMaterialStatus: Dictionary.fromObject(SalesOrderMaterialStatus),
  SalesOrderMaterialAcquireType: Dictionary.fromObject(SalesOrderMaterialAcquireType),
  SalesOrderMaterialProgress: Dictionary.fromObject(SalesOrderMaterialProgress),
  SupplierMaterialStatus: Dictionary.fromObject(SupplierMaterialStatus),
  MaterialPlanStatus: Dictionary.fromObject(MaterialPlanStatus),
  MaterialPlanType: Dictionary.fromObject(MaterialPlanType),
  MaterialRequirementStatus: Dictionary.fromObject(MaterialRequirementStatus),
  MaterialFulfillmentType: Dictionary.fromObject(MaterialFulfillmentType),
  ProductionPlanType: Dictionary.fromObject(ProductionPlanType),
  ProductionRequirementType: Dictionary.fromObject(ProductionRequirementType),
  ProductionPlanStatus: Dictionary.fromObject(ProductionPlanStatus),
  ProductionStatus: Dictionary.fromObject(ProductionStatus),
  DeliveryPlanType: Dictionary.fromObject(DeliveryPlanType),
  DeliveryRequirementType: Dictionary.fromObject(DeliveryRequirementType),
  DeliveryPlanStatus: Dictionary.fromObject(DeliveryPlanStatus),
  DeliveryStatus: Dictionary.fromObject(DeliveryStatus),
  StyleStatus: Dictionary.fromObject(StyleStatus),
  MaterialPurchaseOrderStatus: Dictionary.fromObject(MaterialPurchaseOrderStatus),
  MaterialPurchaseContractStatus: Dictionary.fromObject(MaterialPurchaseContractStatus),
  MaterialPurchaseOtherFeeStatus: Dictionary.fromObject(MaterialPurchaseOtherFeeStatus),
  PurchaseType: Dictionary.fromObject(PurchaseType),
  PurchasePurpose: Dictionary.fromObject(PurchasePurpose),
  MaterialDeliveryDestinationType: Dictionary.fromObject(MaterialDeliveryDestinationType),
  MaterialDeliveryProgress: Dictionary.fromObject(MaterialDeliveryProgress),
  MaterialDeliveryNotesStatus: Dictionary.fromObject(MaterialDeliveryNotesStatus),
  PurchaseSettlementBizType: Dictionary.fromObject(PurchaseSettlementBizType),
  SettlementStatus: Dictionary.fromObject(SettlementStatus),
  ProductionMode: Dictionary.fromObject(ProductionMode),
  ProductionContractStatus: Dictionary.fromObject(ProductionContractStatus),
  PurchaseContractStatus: Dictionary.fromObject(PurchaseContractStatus),
  PurchaseDeliveryDestinationType: Dictionary.fromObject(PurchaseDeliveryDestinationType),
  PurchaseDeliveryProgress: Dictionary.fromObject(PurchaseDeliveryProgress),
  PurchaseDeliveryNotesStatus: Dictionary.fromObject(PurchaseDeliveryNotesStatus),
  SettlementOrderStatus: Dictionary.fromObject(SettlementOrderStatus),
  SettlementOrderFeeDetailType: Dictionary.fromObject(SettlementOrderFeeDetailType),
};

