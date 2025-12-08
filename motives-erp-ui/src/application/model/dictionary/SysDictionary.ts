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
import SalesOrderExecutionStatus from "@/application/model/enums/SalesOrderExecutionStatus.ts";
import SalesOrderBudgetStatus from "@/application/model/enums/SalesOrderBudgetStatus.ts";
import SalesOrderQuotationStatus from "@/application/model/enums/SalesOrderQuotationStatus.ts";
import SalesOrderExecutionBudgetStatus from "@/application/model/enums/SalesOrderExecutionBudgetStatus.ts";
import SalesOrderMaterialStatus from "@/application/model/enums/SalesOrderMaterialStatus.ts";
import SalesOrderMaterialAcquireType from "@/application/model/enums/SalesOrderMaterialAcquireType.ts";
import SalesOrderMaterialProgress from "@/application/model/enums/SalesOrderMaterialProgress.ts";
import MaterialRequirementStatus from "@/application/model/enums/MaterialRequirementStatus.ts";
import SupplierMaterialStatus from "@/application/model/enums/SupplierMaterialStatus.ts";
import PurchaseOrderItemType from "@/application/model/enums/PurchaseOrderItemType.ts";
import PurchaseOrderStatus from "@/application/model/enums/PurchaseOrderStatus.ts";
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
  SalesOrderExecutionStatus: Dictionary.fromObject(SalesOrderExecutionStatus),
  MaterialCategory: Dictionary.fromObject(MaterialCategory),
  MaterialStatus: Dictionary.fromObject(MaterialStatus),
  SalesOrderBudgetStatus: Dictionary.fromObject(SalesOrderBudgetStatus),
  SalesOrderQuotationStatus: Dictionary.fromObject(SalesOrderQuotationStatus),
  SalesOrderExecutionBudgetStatus: Dictionary.fromObject(SalesOrderExecutionBudgetStatus),
  SalesOrderMaterialStatus: Dictionary.fromObject(SalesOrderMaterialStatus),
  SalesOrderMaterialAcquireType: Dictionary.fromObject(SalesOrderMaterialAcquireType),
  SalesOrderMaterialProgress: Dictionary.fromObject(SalesOrderMaterialProgress),
  MaterialRequirementStatus: Dictionary.fromObject(MaterialRequirementStatus),
  SupplierMaterialStatus: Dictionary.fromObject(SupplierMaterialStatus),
  PurchaseOrderItemType: Dictionary.fromObject(PurchaseOrderItemType),
  PurchaseOrderStatus: Dictionary.fromObject(PurchaseOrderStatus),
};

