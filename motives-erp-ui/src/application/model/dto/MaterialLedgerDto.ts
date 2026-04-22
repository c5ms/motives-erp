import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts'
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts'
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts'
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts'

export interface MaterialLedgerDto {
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
  buyerId?: number
  isOverseas?: boolean
  material?: Partial<MaterialDto>
  supplier?: Partial<SupplierDto>
  factory?: Partial<FactoryDto>
  customer?: Partial<CustomerDto>
  style?: { 
    id?: number
    styleNo?: string
    styleName?: string
    styleSeason?: string
    styleYear?: number
  }
  productionSchedule?: { id?: number; no?: string }
  bulkOrder?: { id?: number; orderNo?: string; styleNo?: string }
  contract?: { id?: number; no?: string }
  buyer?: { id?: number; name?: string; shortName?: string }
  businessDate?: string
  contractUnitPrice?: number
  settledUnitPrice?: number
  invoiceUnitPrice?: number
  adjustedUnitPrice?: number
  markupCoefficient?: number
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