import type { ShipmentVo } from '@/application/model/dto/ShipmentVo.ts'
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts'
import type { MaterialPurchaseReceiptVo } from '@/application/model/dto/MaterialPurchaseReceiptVo.ts'
import type { MaterialPurchaseSettlementDto } from '@/application/model/dto/MaterialPurchaseSettlementDto.ts'
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts'
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts'
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts'
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts'
import type { StyleDto } from '@/application/model/dto/StyleDto.ts'
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts'
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts'
import type { BulkMaterialCostFreightDto } from '@/application/model/dto/BulkMaterialCostFreightDto.ts'

export interface BulkMaterialCostDto {
  id?: number
  consumeQty?: number
  ledgerQty?: number
  conversionRate?: number
  purchaseUnit?: string
  baseUnit?: string
  invoiceUnitPrice?: number
  consumeAmount?: number
  consumeAmountUsd?: number
  currency?: string
  materialColor?: string
  materialColorEn?: string
  materialCategory?: string
  contractNo?: string
  taxRate?: number
  shipDate?: string
  shipmentId?: number
  shipment?: Partial<ShipmentVo>
  productionScheduleId?: number
  productionSchedule?: Partial<ProductionScheduleDto>
  materialId?: number
  material?: Partial<MaterialDto>
  receiptItemId?: number
  receiptId?: number
  receipt?: Partial<MaterialPurchaseReceiptVo>
  settlementId?: number
  settlement?: Partial<MaterialPurchaseSettlementDto>
  supplierId?: number
  supplier?: Partial<SupplierDto>
  factoryId?: number
  factory?: Partial<FactoryDto>
  companyId?: number
  company?: Partial<CompanyDto>
  customerId?: number
  customer?: Partial<CustomerDto>
  styleId?: number
  style?: Partial<StyleDto>
  orderId?: number
  order?: Partial<BulkOrderDto>
  freightCosts?: BulkMaterialCostFreightDto[]
  totalFreightCostUsd?: number
}