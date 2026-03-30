import type { BulkShipmentDto } from './BulkShipmentDto'
import type { StyleDto } from './StyleDto'
import type { CustomerDto } from './CustomerDto'

interface Allow {
  allow: boolean
  reason?: string
}

export interface BulkShipmentCostDto {
  id?: number
  no?: string
  styleId?: number
  style?: Partial<StyleDto>
  customerId?: number
  customer?: Partial<CustomerDto>
  materialCost?: number
  processingCost?: number
  shippingCost?: number
  customsCost?: number
  commissionCost?: number
  totalCost?: number
  totalShipQuantity?: number
  unitCost?: number
  status?: string
  shipments?: Partial<BulkShipmentDto>[]
  version?: number
  createAt?: string
  $action?: {
    edit?: Allow
    submit?: Allow
    effect?: Allow
    revoke?: Allow
    delete?: Allow
  }
}
