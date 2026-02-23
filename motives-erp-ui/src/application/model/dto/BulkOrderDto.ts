import type {CustomerVo} from "../vo/CustomerVo";
import type {BulkQuotationVo} from "../vo/BulkQuotationVo"
import type {BulkBomVo} from "@/application/model/vo/BulkBomVo"
import type {BulkBudgetVo} from "../vo/BulkBudgetVo"
import type {BulkBudgetItemVo} from "../vo/BulkBudgetItemVo"
import type {FactoryVo} from "../vo/FactoryVo"
import type {BulkTechnicVo} from "@/application/model/vo/BulkTechnicVo"

export interface BulkOrderDto {
  id?: number;
  version?: number;
  no?: string;
  orderDate?: string | null;
  styleNo?: string;
  styleDescription?: string;
  po?: string;
  poItem?: string;
  budget?: BulkBudgetVo;
  budgetItem?: BulkBudgetItemVo;
  bom?: BulkBomVo;
  technicId?: number;
  technic?: BulkTechnicVo;
  unitPrice?: number | null;
  deliveryDate?: string | null;
  deliveryAddress?: string;
  image?: string;
  customerId?: number;
  customer?: CustomerVo;
  quotationId?: number | null;
  quotation?: BulkQuotationVo | null;
  bomId?: number | null;
  productName?: string;
  currency?: string;
  unit?: string;
  sizes?: string[];
  color?: string;
  totalQuantity?: number | null;
  season?: string;
  incoterms?: string;
  paymentMethod?: string;
  mainFabric?: string;
  mainComposition?: string;
  factoryId?: number | null;
  factory?: FactoryVo;
  status?: string;
  scheduleStatus?: string;
  quotationStatus?: string;
  budgetStatus?: string;
  remark?: string;
  items?: BulkOrderItemDto[];
  createAt?: string;
  updateAt?: string;
}

export interface BulkOrderItemDto {
  id?: number;
  isSample?: boolean;
  size?: string;
  originalQuantity?: number;
  additionalQuantity?: number;
  additionalRate?: number;
  totalQuantity?: number;
  remark?: string;
  sampleType?: string;
  deliveryDate?: string | null;
  isCharge?: boolean;
}
