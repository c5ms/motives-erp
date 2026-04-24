import type { BulkBomDto } from '@/application/model/dto/BulkBomDto.ts';
import type { BulkBudgetDto } from '@/application/model/dto/BulkBudgetDto.ts';
import type { BulkBudgetItemDto } from '@/application/model/dto/BulkBudgetItemDto.ts';
import type { BulkOrderItemDto } from '@/application/model/dto/BulkOrderItemDto.ts';
import type { BulkQuotationDto } from '@/application/model/dto/BulkQuotationDto.ts';
import type { BulkTechnicDto } from '@/application/model/dto/BulkTechnicDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface BulkOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  $action?: {
    edit: boolean;
    submit: boolean;
    delete: boolean;
    revoke: boolean;
  };
  no?: string;
  orderDate?: string;
  styleId?: number;
  style?: Partial<StyleDto>;
  styleDescription?: string;
  po?: string;
  poItem?: string;
  unitPrice?: number;
  deliveryDate?: string;
  deliveryAddress?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  quotationId?: number;
  quotation?: Partial<BulkQuotationDto>;
  bomId?: number;
  bom?: Partial<BulkBomDto>;
  vasBomId?: number;
  vasBom?: {
    id?: number;
    no?: string;
    status?: string;
  };
  budget?: Partial<BulkBudgetDto>;
  budgetItem?: Partial<BulkBudgetItemDto>;
  technicId?: number;
  technic?: Partial<BulkTechnicDto>;
  currency?: string;
  sizes?: Array<string>;
  color?: string;
  totalOrderQuantity?: number;
  totalOrderAmount?: number;
  incoterms?: string;
  paymentMethod?: string;
  mainFabric?: string;
  mainComposition?: string;
  takingFactoryId?: number;
  takingFactory?: Partial<FactoryDto>;
  status?: string;
  isDelivered?: boolean;
  remark?: string;
  items?: Array<BulkOrderItemDto>;
  quotationStatus?: string;
  budgetStatus?: string;
  scheduleStatus?: string;
  productionStatus?: string;
  deliveryStatus?: string;
  scheduledQty?: number;
  unscheduledQty?: number;
  productionScheduleId?: number;
  scheduleSummary?: BulkOrderScheduleSummary;
}

export interface BulkOrderScheduleSummary {
  totalScheduleQty?: number;
  totalProducedQty?: number;
  totalDeliveredQty?: number;
  factories?: FactorySummary[];
}

export interface FactorySummary {
  factoryId?: number;
  factoryName?: string;
  scheduleQty?: number;
  status?: string;
}
