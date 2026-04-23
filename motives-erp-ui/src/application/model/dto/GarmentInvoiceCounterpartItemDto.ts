import type { MaterialVo } from '@/application/model/vo/MaterialVo.ts'
import type { SupplierVo } from '@/application/model/vo/SupplierVo.ts'
import type { FactoryVo } from '@/application/model/vo/FactoryVo.ts'
import type { CompanyVo } from '@/application/model/vo/CompanyVo.ts'

export interface GarmentInvoiceCounterpartItemDto {
  id?: number
  materialCostId?: number
  material?: MaterialVo
  supplier?: SupplierVo
  factory?: FactoryVo
  company?: CompanyVo
  materialColor?: string
  contractNo?: string
  receiptNo?: string
  currency?: string
  qty?: number
  unitPrice?: number
  counterpartAmount?: number
  counterpartUnitPrice?: number
  invoiceStatus?: string
  invoicedAmount?: number
  invoiceNos?: string[]
  remark?: string
}