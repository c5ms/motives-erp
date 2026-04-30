import type { MaterialVo } from '@/application/model/vo/MaterialVo.ts'
import type { SupplierVo } from '@/application/model/vo/SupplierVo.ts'
import type { FactoryVo } from '@/application/model/vo/FactoryVo.ts'
import type { CustomerVo } from '@/application/model/vo/CustomerVo.ts'
import type { StyleVo } from '@/application/model/vo/StyleVo.ts'
import type { BulkOrderVo } from '@/application/model/vo/BulkOrderVo.ts'
import type { CompanyVo } from '@/application/model/vo/CompanyVo.ts'

export interface MaterialPurchaseContractVo {
  id?: number
  no?: { value?: string }
  company?: CompanyVo
}

export interface ProductionScheduleVo {
  id?: number
  no?: { value?: string }
}

export interface MaterialInboundLedgerDto {
  id?: number
  receiptItemId?: number
  receiptId?: number
  settlementId?: number
  productionScheduleId?: number
  materialId?: number
  supplierId?: number
  factoryId?: number
  customerId?: number
  styleId?: number
  bulkOrderId?: number

  material?: MaterialVo
  supplier?: SupplierVo
  factory?: FactoryVo
  customer?: CustomerVo
  style?: StyleVo
  productionSchedule?: ProductionScheduleVo
  bulkOrder?: BulkOrderVo
  contract?: MaterialPurchaseContractVo

  businessDate?: string
  settledUnitPrice?: number
  invoiceUnitPrice?: number
  currency?: string

  inQty?: number
  inAmount?: number
  outQty?: number
  outAmount?: number
  balanceQty?: number
  balanceAmount?: number

  invoicedAmount?: number
  uninvoicedAmount?: number
  invoiceStatus?: string
  invoiceNos?: string[]
}